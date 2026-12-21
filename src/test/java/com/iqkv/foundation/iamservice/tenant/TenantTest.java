package com.iqkv.foundation.iamservice.tenant;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tenant Tests")
class TenantTest {

  @Test
  @DisplayName("Should get and set all fields")
  void shouldGetAndSetAllFields() {
    Tenant tenant = new Tenant();
    UUID id = UUID.randomUUID();
    String tenantKey = "test-tenant";
    String name = "Test Tenant";
    TenantStatus status = TenantStatus.ACTIVE;
    LocalDateTime createdAt = LocalDateTime.now();
    LocalDateTime updatedAt = LocalDateTime.now();
    String createdBy = "system";
    String updatedBy = "admin";
    Boolean isDefault = true;
    String tenantModeOrigin = "single";

    tenant.setId(id);
    tenant.setTenantKey(tenantKey);
    tenant.setName(name);
    tenant.setStatus(status);
    tenant.setCreatedAt(createdAt);
    tenant.setUpdatedAt(updatedAt);
    tenant.setCreatedBy(createdBy);
    tenant.setUpdatedBy(updatedBy);
    tenant.setIsDefault(isDefault);
    tenant.setTenantModeOrigin(tenantModeOrigin);

    assertThat(tenant.getId()).isEqualTo(id);
    assertThat(tenant.getTenantKey()).isEqualTo(tenantKey);
    assertThat(tenant.getName()).isEqualTo(name);
    assertThat(tenant.getStatus()).isEqualTo(status);
    assertThat(tenant.getCreatedAt()).isEqualTo(createdAt);
    assertThat(tenant.getUpdatedAt()).isEqualTo(updatedAt);
    assertThat(tenant.getCreatedBy()).isEqualTo(createdBy);
    assertThat(tenant.getUpdatedBy()).isEqualTo(updatedBy);
    assertThat(tenant.getIsDefault()).isEqualTo(isDefault);
    assertThat(tenant.getTenantModeOrigin()).isEqualTo(tenantModeOrigin);
  }
}
