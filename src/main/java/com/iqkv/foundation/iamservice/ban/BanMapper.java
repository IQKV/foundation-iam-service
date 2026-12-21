package com.iqkv.foundation.iamservice.ban;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface BanMapper {

  void insert(Ban ban);

  void update(Ban ban);

  Optional<Ban> findById(UUID id);

  Optional<Ban> findActiveBan(@Param("userId") UUID userId,
                              @Param("tenantKey") String tenantKey);

  Optional<Ban> findActivePlatformBan(@Param("userId") UUID userId);

  Optional<Ban> findActiveTenantBan(@Param("userId") UUID userId,
                                    @Param("tenantKey") String tenantKey);

  List<Ban> findAllByUserId(UUID userId);

  List<Ban> findAllByTenantKey(String tenantKey);

  void deleteById(UUID id);

  void deleteByUserIdAndTypeAndTenantKey(@Param("userId") UUID userId,
                                         @Param("type") BanType type,
                                         @Param("tenantKey") String tenantKey);
}
