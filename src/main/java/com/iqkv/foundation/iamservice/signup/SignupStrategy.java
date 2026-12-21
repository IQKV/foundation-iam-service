package com.iqkv.foundation.iamservice.signup;

import com.iqkv.foundation.iamservice.user.dto.UserDtos;

/**
 * Strategy interface for mode-specific user registration logic.
 *
 * <p>Implementations are selected via {@code @ConditionalOnProperty} based on
 * {@code iqkv.platform.rollout-mode}:
 * <ul>
 *   <li>{@link MultiTenantSignupStrategy} — creates a new tenant per signup for {@code MULTI_TENANT} mode</li>
 *   <li>{@link SingleTenantSignupStrategy} — joins the default tenant for {@code SINGLE_TENANT} mode</li>
 * </ul>
 */
public interface SignupStrategy {

  /**
   * Registers a new user according to the active rollout mode.
   *
   * @param request the registration request
   * @return signup result containing user, tenant, membership, and granted authorities
   * @throws com.iqkv.foundation.iamservice.shared.exception.TenantAlreadyExistsException           if tenant name is taken (multi-tenant only)
   * @throws com.iqkv.foundation.iamservice.shared.exception.TenantMembershipAlreadyExistsException if user is already a member of the tenant
   */
  SignupResult execute(UserDtos.RegisterUserRequest request);
}
