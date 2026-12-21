package com.iqkv.foundation.iamservice.passwordreset.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class PasswordResetDtos {

  private PasswordResetDtos() {
  }

  public record ForgotPasswordRequest(
      @NotBlank @Email String email) {
  }

  public record ResetPasswordRequest(
      @NotBlank String token,
      @NotBlank @Size(min = 8, max = 128) String newPassword) {
  }
}
