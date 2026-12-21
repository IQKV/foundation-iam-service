package com.iqkv.foundation.iamservice.email.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("EmailVerificationDtos Tests")
class EmailVerificationDtosTest {

  @Test
  @DisplayName("Should create VerifyEmailRequest")
  void shouldCreateVerifyEmailRequest() {
    var request = new EmailVerificationDtos.VerifyEmailRequest("verification-token");

    assertThat(request.token()).isEqualTo("verification-token");
  }

  @Test
  @DisplayName("Should create ResendVerificationRequest")
  void shouldCreateResendVerificationRequest() {
    var request = new EmailVerificationDtos.ResendVerificationRequest("user@example.com");

    assertThat(request.email()).isEqualTo("user@example.com");
  }
}
