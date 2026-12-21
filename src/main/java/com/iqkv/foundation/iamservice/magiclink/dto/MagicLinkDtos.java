package com.iqkv.foundation.iamservice.magiclink.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public final class MagicLinkDtos {

  private MagicLinkDtos() {
  }

  public record InitiateMagicLinkRequest(
      @NotBlank @Email String email,
      String tenantKey) {
  }

  public record ExchangeMagicLinkRequest(
      @NotBlank String token) {
  }
}

