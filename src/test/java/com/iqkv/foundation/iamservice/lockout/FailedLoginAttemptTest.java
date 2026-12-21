package com.iqkv.foundation.iamservice.lockout;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("FailedLoginAttempt Tests")
class FailedLoginAttemptTest {

  @Test
  @DisplayName("Should get and set all fields")
  void shouldGetAndSetAllFields() {
    FailedLoginAttempt attempt = new FailedLoginAttempt();
    UUID id = UUID.randomUUID();
    String email = "test@example.com";
    Instant attemptedAt = Instant.now();

    attempt.setId(id);
    attempt.setEmail(email);
    attempt.setAttemptedAt(attemptedAt);

    assertThat(attempt.getId()).isEqualTo(id);
    assertThat(attempt.getEmail()).isEqualTo(email);
    assertThat(attempt.getAttemptedAt()).isEqualTo(attemptedAt);
  }
}
