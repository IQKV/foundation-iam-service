package com.iqkv.foundation.iamservice.platformadmin;

import java.util.List;

import com.iqkv.foundation.iamservice.platformadmin.dto.PlatformAdminDtos;
import com.iqkv.foundation.iamservice.user.User;

public final class PlatformAdminDtoMapper {

  private PlatformAdminDtoMapper() {
  }

  public static PlatformAdminDtos.AdminAccountResponse toAccountResponse(
      final User user,
      final List<String> platformAuthorities) {
    if (user == null) {
      throw new IllegalArgumentException("user must not be null");
    }
    return new PlatformAdminDtos.AdminAccountResponse(
        user.getId(),
        user.getEmail(),
        user.getFirstName(),
        user.getLastName(),
        user.getStatus() != null ? user.getStatus().name() : null,
        user.isEmailVerified(),
        platformAuthorities,
        user.getCreatedAt(),
        user.getUpdatedAt());
  }
}
