/*
 * Copyright 2026 iQKV Foundation Team.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.iqkv.foundation.iamservice.signup;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.iqkv.foundation.entitlement.plan.PlanResolver;
import com.iqkv.foundation.iamservice.infrastructure.config.NotificationConfigurationProperties;
import com.iqkv.foundation.iamservice.membership.MembershipStatus;
import com.iqkv.foundation.iamservice.membership.TenantMemberAuthority;
import com.iqkv.foundation.iamservice.membership.TenantMemberAuthorityMapper;
import com.iqkv.foundation.iamservice.membership.TenantMembership;
import com.iqkv.foundation.iamservice.membership.TenantMembershipMapper;
import com.iqkv.foundation.iamservice.shared.exception.EmailAlreadyRegisteredException;
import com.iqkv.foundation.iamservice.shared.exception.PlanMemberQuotaException;
import com.iqkv.foundation.iamservice.shared.exception.TenantMembershipAlreadyExistsException;
import com.iqkv.foundation.iamservice.shared.exception.TenantNotFoundException;
import com.iqkv.foundation.iamservice.shared.exception.UserNotFoundException;
import com.iqkv.foundation.iamservice.shared.util.UserServiceConstants;
import com.iqkv.foundation.iamservice.tenant.DefaultTenantResolver;
import com.iqkv.foundation.iamservice.tenant.Tenant;
import com.iqkv.foundation.iamservice.tenant.TenantMapper;
import com.iqkv.foundation.iamservice.usage.IamUsageReporter;
import com.iqkv.foundation.iamservice.user.AccountStatus;
import com.iqkv.foundation.iamservice.user.User;
import com.iqkv.foundation.iamservice.user.UserMapper;
import com.iqkv.foundation.iamservice.user.dto.UserDtos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * {@link SignupStrategy} implementation for {@code SINGLE_TENANT} mode.
 *
 * <p>Resolves the default tenant via {@link DefaultTenantResolver} and creates a membership
 * for the registering user. Does NOT create a new tenant row and does NOT publish a
 * {@code tenant.created} event (already published at bootstrap). Grants {@code MEMBER}
 * authority (not {@code TENANT_OWNER}).
 */
@Service
@ConditionalOnProperty(name = "iqkv.platform.rollout-mode", havingValue = "SINGLE_TENANT")
public class SingleTenantSignupStrategy implements SignupStrategy {

  private static final Logger log = LoggerFactory.getLogger(SingleTenantSignupStrategy.class);

  private final UserMapper userMapper;
  private final TenantMapper tenantMapper;
  private final TenantMembershipMapper membershipMapper;
  private final TenantMemberAuthorityMapper authorityMapper;
  private final DefaultTenantResolver defaultTenantResolver;
  private final PasswordEncoder passwordEncoder;
  private final PlanResolver planResolver;
  private final IamUsageReporter usageReporter;
  private final NotificationConfigurationProperties notificationProps;

  public SingleTenantSignupStrategy(final UserMapper userMapper,
                                    final TenantMapper tenantMapper,
                                    final TenantMembershipMapper membershipMapper,
                                    final TenantMemberAuthorityMapper authorityMapper,
                                    final DefaultTenantResolver defaultTenantResolver,
                                    final PasswordEncoder passwordEncoder,
                                    final PlanResolver planResolver,
                                    final IamUsageReporter usageReporter,
                                    final NotificationConfigurationProperties notificationProps) {
    this.userMapper = userMapper;
    this.tenantMapper = tenantMapper;
    this.membershipMapper = membershipMapper;
    this.authorityMapper = authorityMapper;
    this.defaultTenantResolver = defaultTenantResolver;
    this.passwordEncoder = passwordEncoder;
    this.planResolver = planResolver;
    this.usageReporter = usageReporter;
    this.notificationProps = notificationProps;
  }

  private static final String PLATFORM_TENANT_KEY = "platform";

  @Override
  @Transactional
  public SignupResult execute(final UserDtos.RegisterUserRequest request) {
    // Step 1: Ignore tenantName field if present (log debug message per requirement 4.4)
    if (request.tenantName() != null && !request.tenantName().isBlank()) {
      log.debug("Single-tenant mode: ignoring provided tenantName='{}' from signup request for user={}",
          request.tenantName(), request.email());
    }

    // Step 2: Upsert user (atomic, eliminates TOCTOU). A no-op insert means the
    // (case-insensitive) email is already registered — reject instead of silently
    // attaching a membership to the existing account.
    final var user = new User();
    user.setId(UUID.randomUUID());
    user.setEmail(request.email());
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    user.setFirstName(request.firstName());
    user.setLastName(request.lastName());
    user.setStatus(AccountStatus.ACTIVE);
    user.setEmailVerified(false);
    user.setLocale(notificationProps.defaultLocale());
    user.setProfileCompleted(true); // name provided at signup — profile is immediately complete
    user.setCreatedAt(LocalDateTime.now());
    user.setUpdatedAt(LocalDateTime.now());
    user.setCreatedBy("system");
    user.setUpdatedBy("system");

    final int inserted = userMapper.upsertByEmail(user);
    if (inserted == 0) {
      throw new EmailAlreadyRegisteredException("Email already registered: " + request.email());
    }
    final User canonicalUser = userMapper.findByEmail(request.email())
        .orElseThrow(() -> new UserNotFoundException("User not found after upsert: " + request.email()));

    // Step 3: Resolve default tenant key via DefaultTenantResolver
    final String defaultTenantKey = defaultTenantResolver.resolveDefaultTenantKey();
    final Tenant defaultTenant = tenantMapper.findByTenantKey(defaultTenantKey)
        .orElseThrow(() -> new TenantNotFoundException("Default tenant not found: " + defaultTenantKey));

    // Step 4: Check if membership already exists; throw exception if duplicate
    if (membershipMapper.existsByUserIdAndTenantKey(canonicalUser.getId(), defaultTenantKey)) {
      throw new TenantMembershipAlreadyExistsException();
    }

    // Step 4a: Quota check — enforce maxUsers from the active plan (0 = unlimited)
    final int maxUsers = planResolver.resolveEntitlement(defaultTenant.getActivePlanCode()).maxUsers();
    if (maxUsers > 0) {
      final long current = membershipMapper.countByTenantKey(defaultTenantKey);
      if (current >= maxUsers) {
        throw new PlanMemberQuotaException(current, maxUsers);
      }
    }

    // Step 5: Create membership with status=ACTIVE
    final var membership = new TenantMembership();
    membership.setId(UUID.randomUUID());
    membership.setUserId(canonicalUser.getId());
    membership.setTenantKey(defaultTenantKey);
    membership.setStatus(MembershipStatus.ACTIVE);
    membership.setCreatedAt(LocalDateTime.now());
    membership.setUpdatedAt(LocalDateTime.now());
    membership.setCreatedBy(canonicalUser.getId().toString());
    membership.setUpdatedBy(canonicalUser.getId().toString());
    membershipMapper.insert(membership);
    usageReporter.reportMemberCountDelta(defaultTenantKey, 1L);

    // Step 6: Grant MEMBER authority
    final var memberAuthority = new TenantMemberAuthority();
    memberAuthority.setId(UUID.randomUUID());
    memberAuthority.setMembershipId(membership.getId());
    memberAuthority.setAuthority(UserServiceConstants.AUTHORITY_MEMBER);
    authorityMapper.insert(memberAuthority);

    // Step 6a: Grant TENANT_OWNER authority
    final var ownerAuthority = new TenantMemberAuthority();
    ownerAuthority.setId(UUID.randomUUID());
    ownerAuthority.setMembershipId(membership.getId());
    ownerAuthority.setAuthority(UserServiceConstants.AUTHORITY_TENANT_OWNER);
    authorityMapper.insert(ownerAuthority);

    // Step 7: Add user to platform tenant with MEMBER authority if not already a member
    ensurePlatformMembership(canonicalUser);

    // NOTE: Do NOT publish tenant.created event — already published at bootstrap

    log.info("Single-tenant signup: userId={}, defaultTenantKey={}", canonicalUser.getId(), defaultTenantKey);

    return new SignupResult(
        canonicalUser,
        defaultTenant,
        membership,
        List.of(UserServiceConstants.AUTHORITY_MEMBER, UserServiceConstants.AUTHORITY_TENANT_OWNER));
  }

  /**
   * Ensures the user has an active membership in the platform tenant with MEMBER authority.
   * Idempotent - skips creation if membership already exists.
   */
  private void ensurePlatformMembership(final User user) {
    if (!membershipMapper.existsByUserIdAndTenantKey(user.getId(), PLATFORM_TENANT_KEY)) {
      log.info("Adding user {} to platform tenant", user.getId());

      final var platformMembership = new TenantMembership();
      platformMembership.setId(UUID.randomUUID());
      platformMembership.setUserId(user.getId());
      platformMembership.setTenantKey(PLATFORM_TENANT_KEY);
      platformMembership.setStatus(MembershipStatus.ACTIVE);
      platformMembership.setCreatedAt(LocalDateTime.now());
      platformMembership.setUpdatedAt(LocalDateTime.now());
      platformMembership.setCreatedBy(user.getId().toString());
      platformMembership.setUpdatedBy(user.getId().toString());
      membershipMapper.insert(platformMembership);
      usageReporter.reportMemberCountDelta(PLATFORM_TENANT_KEY, 1L);

      final var platformAuthority = new TenantMemberAuthority();
      platformAuthority.setId(UUID.randomUUID());
      platformAuthority.setMembershipId(platformMembership.getId());
      platformAuthority.setAuthority(UserServiceConstants.AUTHORITY_MEMBER);
      authorityMapper.insert(platformAuthority);
    }
  }
}
