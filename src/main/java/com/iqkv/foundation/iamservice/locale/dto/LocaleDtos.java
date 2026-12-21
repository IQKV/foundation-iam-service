package com.iqkv.foundation.iamservice.locale.dto;

public final class LocaleDtos {

  private LocaleDtos() {
  }

  public record LocaleResponse(
      String code,
      String name,
      String nativeName,
      boolean isActive,
      boolean isDefault) {
  }
}
