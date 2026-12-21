package com.iqkv.foundation.iamservice.ban;

import java.util.UUID;

import com.iqkv.foundation.iamservice.ban.dto.BanDtos;

public interface BanService {

  BanDtos.BanResponse banUserPlatform(UUID userId, UUID initiatorId, BanDtos.CreateBanRequest request);

  void unbanUserPlatform(UUID userId, UUID initiatorId);

  BanDtos.BanResponse banUserTenant(UUID userId, String tenantKey, UUID initiatorId, BanDtos.CreateBanRequest request);

  void unbanUserTenant(UUID userId, String tenantKey, UUID initiatorId);

  boolean isUserBanned(UUID userId, String tenantKey);
}
