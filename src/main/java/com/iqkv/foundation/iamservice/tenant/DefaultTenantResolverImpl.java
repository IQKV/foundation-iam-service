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

import java.time.LocalDateTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Default implementation of {@link DefaultTenantResolver}.
 *
 * <p>Resolves the default tenant key using the following priority chain:
 * <ol>
 *   <li>Database row where {@code is_default = true}</li>
 *   <li>Insert a new tenant row with key {@code "platform"}</li>
 * </ol>
 *
 * <p>Thread-safety is ensured by the database partial unique index on {@code is_default = true},
 * combined with the {@code INSERT ... ON CONFLICT DO NOTHING} pattern in
 * {@link TenantMapper#insertIfAbsentDefault(Tenant)}.
 */
@Component
@ConditionalOnProperty(name = "iqkv.platform.rollout-mode", havingValue = "SINGLE_TENANT")
public class DefaultTenantResolverImpl implements DefaultTenantResolver {

  private static final Logger log = LoggerFactory.getLogger(DefaultTenantResolverImpl.class);

  private static final String TENANT_MODE_ORIGIN_SINGLE_BOOTSTRAP = "SINGLE_BOOTSTRAP";
  static final String DEFAULT_TENANT_KEY = "platform";
  static final String DEFAULT_TENANT_NAME = "Personal Workspace";

  private final TenantMapper tenantMapper;

  public DefaultTenantResolverImpl(final TenantMapper tenantMapper) {
    this.tenantMapper = tenantMapper;
  }

  @Override
  @Transactional
  public String resolveDefaultTenantKey() {
    // Priority 1: existing default tenant in database
    final var existing = tenantMapper.findDefaultTenant();
    if (existing.isPresent()) {
      final String key = existing.get().getTenantKey();
      log.debug("Default tenant key resolved from database: {}", key);
      return key;
    }

    // Priority 2: insert with canonical key "platform"
    return createNewDefaultTenant();
  }

  /**
   * Inserts the canonical default tenant with key {@code "platform"}.
   * Uses {@code INSERT ... ON CONFLICT DO NOTHING} for thread-safety; if a concurrent
   * replica wins the race, we fall back to reading the winner's row.
   */
  private String createNewDefaultTenant() {
    log.info("No default tenant found; creating default tenant with key={}", DEFAULT_TENANT_KEY);
    insertDefaultTenant();

    // After the insert (which may have been a no-op due to conflict), read the actual winner
    return tenantMapper.findDefaultTenant()
        .map(Tenant::getTenantKey)
        .orElseThrow(() -> new DefaultTenantResolutionException(
            "Failed to resolve default tenant after insert attempt."));
  }

  private void insertDefaultTenant() {
    final var tenant = new Tenant();
    tenant.setId(UUID.randomUUID());
    tenant.setTenantKey(DEFAULT_TENANT_KEY);
    tenant.setName(DEFAULT_TENANT_NAME);
    tenant.setStatus(TenantStatus.PROVISIONING);
    tenant.setIsDefault(true);
    tenant.setTenantModeOrigin(TENANT_MODE_ORIGIN_SINGLE_BOOTSTRAP);
    tenant.setCreatedAt(LocalDateTime.now());
    tenant.setUpdatedAt(LocalDateTime.now());
    tenant.setCreatedBy("system");
    tenant.setUpdatedBy("system");
    tenantMapper.insertIfAbsentDefault(tenant);
  }
}
