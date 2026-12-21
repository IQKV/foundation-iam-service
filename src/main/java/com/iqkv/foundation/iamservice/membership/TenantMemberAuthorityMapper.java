package com.iqkv.foundation.iamservice.membership;

import java.util.List;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TenantMemberAuthorityMapper {

  void insert(TenantMemberAuthority authority);

  List<TenantMemberAuthority> findByMembershipId(UUID membershipId);

  List<String> findAuthorityValuesByMembershipId(UUID membershipId);

  void deleteByMembershipId(UUID membershipId);
}
