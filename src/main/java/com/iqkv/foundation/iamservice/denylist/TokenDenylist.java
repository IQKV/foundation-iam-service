package com.iqkv.foundation.iamservice.denylist;

import java.time.Instant;
import java.util.UUID;

public class TokenDenylist {

  private UUID id;
  private String jti;
  private UUID userId;
  private Instant expiresAt;
  private Instant createdAt;

  public UUID getId() {
    return id;
  }

  public void setId(final UUID id) {
    this.id = id;
  }

  public String getJti() {
    return jti;
  }

  public void setJti(final String jti) {
    this.jti = jti;
  }

  public UUID getUserId() {
    return userId;
  }

  public void setUserId(final UUID userId) {
    this.userId = userId;
  }

  public Instant getExpiresAt() {
    return expiresAt;
  }

  public void setExpiresAt(final Instant expiresAt) {
    this.expiresAt = expiresAt;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(final Instant createdAt) {
    this.createdAt = createdAt;
  }
}
