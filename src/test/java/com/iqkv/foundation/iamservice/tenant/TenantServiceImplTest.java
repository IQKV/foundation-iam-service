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

package com.iqkv.foundation.iamservice.tenant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import com.iqkv.foundation.entitlement.plan.PlanResolver;
import com.iqkv.foundation.iamservice.infrastructure.messaging.MessagingService;
import com.iqkv.foundation.iamservice.infrastructure.metrics.IamServiceMetrics;
import com.iqkv.foundation.iamservice.membership.TenantMemberAuthorityMapper;
import com.iqkv.foundation.iamservice.membership.TenantMembershipMapper;
import com.iqkv.foundation.iamservice.tenant.dto.TenantDtos;
import com.iqkv.foundation.iamservice.usage.IamUsageReporter;
import com.iqkv.foundation.iamservice.user.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("TenantServiceImpl patchTenant Tests")
class TenantServiceImplTest {

  private static final String TENANT_KEY = "xk7f2b9a";

  @Mock
  private TenantMapper tenantMapper;
  @Mock
  private TenantMembershipMapper membershipMapper;
  @Mock
  private TenantMemberAuthorityMapper authorityMapper;
  @Mock
  private MessagingService messagingService;
  @Mock
  private UserMapper userMapper;
  @Mock
  private IamServiceMetrics metrics;
  @Mock
  private PlanResolver planResolver;
  @Mock
  private IamUsageReporter usageReporter;

  private TenantServiceImpl tenantService;

  @BeforeEach
  void setUp() {
    tenantService = new TenantServiceImpl(tenantMapper, membershipMapper, authorityMapper,
        messagingService, userMapper, metrics, planResolver, usageReporter);
  }

  @Test
  @DisplayName("Should apply every provided field on patch")
  void shouldApplyProvidedFieldsOnPatch() {
    // Arrange
    when(tenantMapper.findByTenantKey(TENANT_KEY)).thenReturn(Optional.of(existingTenant()));
    final var request = new TenantDtos.AdminUpdateTenantRequest(
        "New Name", TenantStatus.SUSPENDED, "New Display", "1 Main St", "Springfield", "IL",
        "62701", "USA", "BRN-1", "https://acme.test", "ops@acme.test", "America/Chicago", "USD");

    // Act
    final var response = tenantService.patchTenant(TENANT_KEY, request);

    // Assert
    assertThat(response.name()).isEqualTo("New Name");
    assertThat(response.status()).isEqualTo(TenantStatus.SUSPENDED);
    assertThat(response.displayName()).isEqualTo("New Display");
    assertThat(response.streetAddress()).isEqualTo("1 Main St");
    assertThat(response.city()).isEqualTo("Springfield");
    assertThat(response.state()).isEqualTo("IL");
    assertThat(response.zipCode()).isEqualTo("62701");
    assertThat(response.country()).isEqualTo("USA");
    assertThat(response.businessRegistrationNumber()).isEqualTo("BRN-1");
    assertThat(response.website()).isEqualTo("https://acme.test");
    assertThat(response.email()).isEqualTo("ops@acme.test");
    assertThat(response.timezone()).isEqualTo("America/Chicago");
    assertThat(response.currency()).isEqualTo("USD");
    verify(tenantMapper).update(any(Tenant.class));
  }

  @Test
  @DisplayName("Should leave existing fields unchanged when patch fields are null")
  void shouldLeaveFieldsUnchangedWhenNull() {
    // Arrange
    final var existing = existingTenant();
    existing.setDisplayName("Old Display");
    existing.setCity("Old City");
    when(tenantMapper.findByTenantKey(TENANT_KEY)).thenReturn(Optional.of(existing));
    final var request = new TenantDtos.AdminUpdateTenantRequest(
        null, null, null, null, null, null, null, null, null, null, null, null, null);

    // Act
    final var response = tenantService.patchTenant(TENANT_KEY, request);

    // Assert
    assertThat(response.name()).isEqualTo("Old Name");
    assertThat(response.status()).isEqualTo(TenantStatus.ACTIVE);
    assertThat(response.displayName()).isEqualTo("Old Display");
    assertThat(response.city()).isEqualTo("Old City");
  }

  private Tenant existingTenant() {
    final var tenant = new Tenant();
    tenant.setId(UUID.randomUUID());
    tenant.setTenantKey(TENANT_KEY);
    tenant.setName("Old Name");
    tenant.setStatus(TenantStatus.ACTIVE);
    tenant.setCreatedAt(LocalDateTime.now());
    tenant.setUpdatedAt(LocalDateTime.now());
    return tenant;
  }
}
