package com.iqkv.foundation.iamservice.email;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface EmailVerificationTokenMapper {

  void insert(EmailVerificationToken token);

  Optional<EmailVerificationToken> findByToken(String token);

  void deleteByUserId(UUID userId);

  void deleteByExpiresAtBefore(Instant cutoff);

  void incrementResendCount(@Param("userId") UUID userId, @Param("now") Instant now);

  int countResendsWithinWindow(@Param("userId") UUID userId, @Param("since") Instant since);
}
