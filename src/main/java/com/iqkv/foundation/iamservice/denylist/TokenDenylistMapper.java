package com.iqkv.foundation.iamservice.denylist;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TokenDenylistMapper {

  void insert(TokenDenylist entry);

  boolean existsByJti(String jti);

  List<TokenDenylist> findByUserId(UUID userId);

  void deleteByExpiresAtBefore(Instant cutoff);
}
