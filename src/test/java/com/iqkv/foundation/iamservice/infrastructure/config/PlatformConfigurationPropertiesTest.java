package com.iqkv.foundation.iamservice.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("PlatformConfigurationProperties Tests")
class PlatformConfigurationPropertiesTest {

  @Test
  @DisplayName("Should create PlatformConfigurationProperties with SINGLE_TENANT mode")
  void shouldCreateSingleTenantConfiguration() {
    var config = new PlatformConfigurationProperties(RolloutMode.SINGLE_TENANT);

    assertThat(config.rolloutMode()).isEqualTo(RolloutMode.SINGLE_TENANT);
    assertThat(config.getRolloutModeValue()).isEqualTo("SINGLE_TENANT");
  }

  @Test
  @DisplayName("Should create PlatformConfigurationProperties with MULTI_TENANT mode")
  void shouldCreateMultiTenantConfiguration() {
    var config = new PlatformConfigurationProperties(RolloutMode.MULTI_TENANT);

    assertThat(config.rolloutMode()).isEqualTo(RolloutMode.MULTI_TENANT);
    assertThat(config.getRolloutModeValue()).isEqualTo("MULTI_TENANT");
  }
}
