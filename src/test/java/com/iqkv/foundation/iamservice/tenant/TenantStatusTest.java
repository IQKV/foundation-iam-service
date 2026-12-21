package com.iqkv.foundation.iamservice.tenant;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("TenantStatus Tests")
class TenantStatusTest {

  @Test
  @DisplayName("Should have all expected statuses")
  void shouldHaveAllExpectedStatuses() {
    var statuses = TenantStatus.values();

    assertThat(statuses).contains(
        TenantStatus.PROVISIONING,
        TenantStatus.ACTIVE,
        TenantStatus.SUSPENDED,
        TenantStatus.DELETED,
        TenantStatus.PROVISIONING_FAILED
    );
  }

  @Test
  @DisplayName("Should convert from string")
  void shouldConvertFromString() {
    var active = TenantStatus.valueOf("ACTIVE");
    var suspended = TenantStatus.valueOf("SUSPENDED");

    assertThat(active).isEqualTo(TenantStatus.ACTIVE);
    assertThat(suspended).isEqualTo(TenantStatus.SUSPENDED);
  }
}
