package com.iqkv.foundation.iamservice.membership;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TenantMembershipMapper {

  void insert(TenantMembership membership);

  Optional<TenantMembership> findByUserIdAndTenantKey(
      @Param("userId") UUID userId,
      @Param("tenantKey") String tenantKey);

  boolean existsByUserIdAndTenantKey(
      @Param("userId") UUID userId,
      @Param("tenantKey") String tenantKey);

  List<TenantMembership> findByTenantKey(String tenantKey);

  long countByTenantKey(@Param("tenantKey") String tenantKey);

  List<TenantMembership> findByUserId(UUID userId);

  void deleteById(UUID id);
}
