package com.iqkv.foundation.iamservice.tenant;

import java.util.List;

import com.iqkv.foundation.tenancy.TenantKeyProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * IAM-service implementation of {@link TenantKeyProvider}.
 *
 * <p>Queries the authoritative {@code public.tenants} table for all tenant keys whose schemas
 * should receive Liquibase migrations on startup. Tenants in the {@code DELETED} state are
 * excluded because their schemas may have been dropped.
 */
@Component
public class AllTenantsKeyProvider implements TenantKeyProvider {

  private static final Logger log = LoggerFactory.getLogger(AllTenantsKeyProvider.class);

  private final TenantMapper tenantMapper;

  public AllTenantsKeyProvider(final TenantMapper tenantMapper) {
    this.tenantMapper = tenantMapper;
  }

  @Override
  public List<String> findAllTenantKeys() {
    final List<String> keys = tenantMapper.findAllTenantKeysForUpgrade();
    log.debug("AllTenantsKeyProvider resolved {} tenant key(s) for schema upgrade", keys.size());
    return keys;
  }
}
