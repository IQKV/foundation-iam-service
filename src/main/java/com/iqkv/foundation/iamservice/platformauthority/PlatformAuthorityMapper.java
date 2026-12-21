package com.iqkv.foundation.iamservice.platformauthority;

import java.util.List;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PlatformAuthorityMapper {

  void insert(PlatformAuthority authority);

  List<String> findAuthorityValuesByUserId(UUID userId);

  boolean existsByUserIdAndRole(UUID userId, String authority);

  void deleteByUserIdAndRole(UUID userId, String authority);
}
