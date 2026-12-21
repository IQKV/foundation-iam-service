package com.iqkv.foundation.iamservice.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("RolloutMode Tests")
class RolloutModeTest {

  @Test
  @DisplayName("Should have SINGLE_TENANT mode")
  void shouldHaveSingleTenantMode() {
    var mode = RolloutMode.SINGLE_TENANT;

    assertThat(mode).isNotNull();
    assertThat(mode.name()).isEqualTo("SINGLE_TENANT");
  }

  @Test
  @DisplayName("Should have MULTI_TENANT mode")
  void shouldHaveMultiTenantMode() {
    var mode = RolloutMode.MULTI_TENANT;

    assertThat(mode).isNotNull();
    assertThat(mode.name()).isEqualTo("MULTI_TENANT");
  }

  @Test
  @DisplayName("Should have exactly two modes")
  void shouldHaveExactlyTwoModes() {
    var modes = RolloutMode.values();

    assertThat(modes).hasSize(2);
    assertThat(modes).containsExactlyInAnyOrder(RolloutMode.SINGLE_TENANT, RolloutMode.MULTI_TENANT);
  }

  @Test
  @DisplayName("Should convert from string")
  void shouldConvertFromString() {
    var singleTenant = RolloutMode.valueOf("SINGLE_TENANT");
    var multiTenant = RolloutMode.valueOf("MULTI_TENANT");

    assertThat(singleTenant).isEqualTo(RolloutMode.SINGLE_TENANT);
    assertThat(multiTenant).isEqualTo(RolloutMode.MULTI_TENANT);
  }
}
