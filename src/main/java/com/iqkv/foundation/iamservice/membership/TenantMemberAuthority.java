package com.iqkv.foundation.iamservice.membership;

import java.util.UUID;

public class TenantMemberAuthority {

  private UUID id;
  private UUID membershipId;
  private String authority;

  public UUID getId() {
    return id;
  }

  public void setId(final UUID id) {
    this.id = id;
  }

  public UUID getMembershipId() {
    return membershipId;
  }

  public void setMembershipId(final UUID membershipId) {
    this.membershipId = membershipId;
  }

  public String getAuthority() {
    return authority;
  }

  public void setAuthority(final String authority) {
    this.authority = authority;
  }
}
