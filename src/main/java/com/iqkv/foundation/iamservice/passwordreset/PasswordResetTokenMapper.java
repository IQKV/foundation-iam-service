package com.iqkv.foundation.iamservice.passwordreset;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PasswordResetTokenMapper {

  void insert(PasswordResetToken token);

  Optional<PasswordResetToken> findByToken(String token);

  void deleteByToken(String token);

  void deleteByUserId(UUID userId);

  void deleteByExpiresAtBefore(Instant cutoff);

  int countByUserIdAndCreatedAtAfter(@Param("userId") UUID userId, @Param("since") Instant since);
}
