package com.iqkv.foundation.iamservice.ban;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("BanType Tests")
class BanTypeTest {

  @Test
  @DisplayName("Should contain exactly PLATFORM and TENANT values")
  void shouldContainExpectedValues() {
    assertThat(BanType.values()).containsExactlyInAnyOrder(BanType.PLATFORM, BanType.TENANT);
  }

  @Test
  @DisplayName("Should resolve from name string")
  void shouldResolveFromName() {
    assertThat(BanType.valueOf("PLATFORM")).isEqualTo(BanType.PLATFORM);
    assertThat(BanType.valueOf("TENANT")).isEqualTo(BanType.TENANT);
  }

  @Test
  @DisplayName("Should throw on unknown name")
  void shouldThrowOnUnknownName() {
    assertThatThrownBy(() -> BanType.valueOf("GLOBAL"))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
