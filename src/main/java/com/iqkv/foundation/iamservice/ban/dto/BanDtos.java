package com.iqkv.foundation.iamservice.ban.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public final class BanDtos {

  private BanDtos() {
  }

  public record CreateBanRequest(
      String reason,
      LocalDateTime expiresAt) {
  }

  public record BanResponse(
      UUID id,
      UUID userId,
      UUID initiatorId,
      String type,
      String tenantKey,
      String reason,
      LocalDateTime expiresAt,
      LocalDateTime createdAt,
      LocalDateTime updatedAt) {
  }
}
