package com.iqkv.foundation.iamservice.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("InvitationConfigurationProperties Tests")
class InvitationConfigurationPropertiesTest {

  @Test
  @DisplayName("Should create InvitationConfigurationProperties")
  void shouldCreateInvitationConfiguration() {
    var config = new InvitationConfigurationProperties(
        Duration.ofDays(7),
        Duration.ofHours(1)
    );

    assertThat(config.tokenTtl()).isEqualTo(Duration.ofDays(7));
    assertThat(config.reaperInterval()).isEqualTo(Duration.ofHours(1));
  }
}
