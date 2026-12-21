package com.iqkv.foundation.iamservice.passwordreset.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("PasswordResetDtos Tests")
class PasswordResetDtosTest {

  @Test
  @DisplayName("Should create ForgotPasswordRequest")
  void shouldCreateForgotPasswordRequest() {
    var request = new PasswordResetDtos.ForgotPasswordRequest("user@example.com");

    assertThat(request.email()).isEqualTo("user@example.com");
  }

  @Test
  @DisplayName("Should create ResetPasswordRequest")
  void shouldCreateResetPasswordRequest() {
    var request = new PasswordResetDtos.ResetPasswordRequest(
        "reset-token",
        "NewPass123!"
    );

    assertThat(request.token()).isEqualTo("reset-token");
    assertThat(request.newPassword()).isEqualTo("NewPass123!");
  }
}
