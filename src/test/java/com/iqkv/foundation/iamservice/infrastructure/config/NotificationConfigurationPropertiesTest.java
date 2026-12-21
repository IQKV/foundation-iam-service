package com.iqkv.foundation.iamservice.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("NotificationConfigurationProperties Tests")
class NotificationConfigurationPropertiesTest {

  @Test
  @DisplayName("Should create NotificationConfigurationProperties")
  void shouldCreateNotificationConfiguration() {
    var config = new NotificationConfigurationProperties(
        "en",
        "https://example.com"
    );

    assertThat(config.defaultLocale()).isEqualTo("en");
    assertThat(config.baseUrl()).isEqualTo("https://example.com");
  }
}
