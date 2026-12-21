package com.iqkv.foundation.iamservice.platformauthority;

import java.time.Instant;
import java.util.UUID;

/**
 * A platform-level authority assigned directly to a user, independent of any tenant membership.
 * Used for authortities such as {@code PLATFORM_ADMIN} that span the entire platform.
 */
public class PlatformAuthority {

  private UUID id;
  private UUID userId;
  private String authority;
  private Instant grantedAt;
  private String grantedBy;

  public UUID getId() {
    return id;
  }

  public void setId(final UUID id) {
    this.id = id;
  }

  public UUID getUserId() {
    return userId;
  }

  public void setUserId(final UUID userId) {
    this.userId = userId;
  }

  public String getRole() {
    return authority;
  }

  public void setRole(final String authority) {
    this.authority = authority;
  }

  public Instant getGrantedAt() {
    return grantedAt;
  }

  public void setGrantedAt(final Instant grantedAt) {
    this.grantedAt = grantedAt;
  }

  public String getGrantedBy() {
    return grantedBy;
  }

  public void setGrantedBy(final String grantedBy) {
    this.grantedBy = grantedBy;
  }
}
