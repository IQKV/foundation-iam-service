package com.iqkv.foundation.iamservice.locale.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("LocaleDtos Tests")
class LocaleDtosTest {

  @Test
  @DisplayName("Should create LocaleResponse")
  void shouldCreateLocaleResponse() {
    var response = new LocaleDtos.LocaleResponse(
        "en-US",
        "English",
        "English",
        true,
        true
    );

    assertThat(response.code()).isEqualTo("en-US");
    assertThat(response.name()).isEqualTo("English");
    assertThat(response.nativeName()).isEqualTo("English");
    assertThat(response.isActive()).isTrue();
    assertThat(response.isDefault()).isTrue();
  }
}
