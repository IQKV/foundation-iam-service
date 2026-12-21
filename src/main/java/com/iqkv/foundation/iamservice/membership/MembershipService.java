package com.iqkv.foundation.iamservice.membership;

import java.util.List;
import java.util.UUID;

public interface MembershipService {

  TenantMembership resolveMembership(UUID userId, String tenantKey);

  List<String> getAuthorities(UUID membershipId);

  void updateMemberAuthorities(UUID actingUserId, String tenantKey, UUID targetUserId, List<String> authorities);

  void transferOwnership(UUID fromUserId, UUID toUserId, String tenantKey);

  List<com.iqkv.foundation.iamservice.user.dto.UserDtos.UserMembershipResponse> getUserMemberships(UUID userId);
}
