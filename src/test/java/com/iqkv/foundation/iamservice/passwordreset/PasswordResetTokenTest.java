package com.iqkv.foundation.iamservice.passwordreset;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("PasswordResetToken Tests")
class PasswordResetTokenTest {

  @Test
  @DisplayName("Should get and set all fields")
  void shouldGetAndSetAllFields() {
    PasswordResetToken token = new PasswordResetToken();
    UUID id = UUID.randomUUID();
    UUID userId = UUID.randomUUID();
    String tokenValue = "test-token";
    Instant expiresAt = Instant.now().plusSeconds(3600);
    Instant createdAt = Instant.now();

    token.setId(id);
    token.setUserId(userId);
    token.setToken(tokenValue);
    token.setExpiresAt(expiresAt);
    token.setCreatedAt(createdAt);

    assertThat(token.getId()).isEqualTo(id);
    assertThat(token.getUserId()).isEqualTo(userId);
    assertThat(token.getToken()).isEqualTo(tokenValue);
    assertThat(token.getExpiresAt()).isEqualTo(expiresAt);
    assertThat(token.getCreatedAt()).isEqualTo(createdAt);
  }
}
