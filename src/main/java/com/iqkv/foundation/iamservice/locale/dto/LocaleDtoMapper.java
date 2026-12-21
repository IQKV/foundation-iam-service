package com.iqkv.foundation.iamservice.locale.dto;

import com.iqkv.foundation.iamservice.locale.Locale;

public final class LocaleDtoMapper {

  private LocaleDtoMapper() {
  }

  public static LocaleDtos.LocaleResponse toResponse(final Locale locale) {
    return new LocaleDtos.LocaleResponse(
        locale.getCode(),
        locale.getName(),
        locale.getNativeName(),
        locale.getIsActive(),
        locale.getIsDefault()
    );
  }
}
