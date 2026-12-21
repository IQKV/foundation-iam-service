package com.iqkv.foundation.iamservice.email.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public final class EmailVerificationDtos {

  private EmailVerificationDtos() {
  }

  public record VerifyEmailRequest(@NotBlank String token) {
  }

  public record ResendVerificationRequest(@NotBlank @Email String email) {
  }
}
