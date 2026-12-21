package com.iqkv.foundation.iamservice.magiclink;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MagicLinkTokenMapper {

  void insert(MagicLinkToken token);

  Optional<MagicLinkToken> findByToken(String token);

  Optional<MagicLinkToken> findByUserIdAndTenantKey(@Param("userId") UUID userId, @Param("tenantKey") String tenantKey);

  void deleteByToken(String token);

  void deleteByUserId(UUID userId);

  void deleteByExpiresAtBefore(Instant cutoff);

  void incrementResendCount(@Param("userId") UUID userId, @Param("now") Instant now);

  int countResendsWithinWindow(@Param("userId") UUID userId, @Param("since") Instant since);
}

