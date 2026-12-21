package com.iqkv.foundation.iamservice.magiclink;

import java.time.Instant;
import java.util.UUID;

public class MagicLinkToken {

  private UUID id;
  private UUID userId;
  private String token;
  private String tenantKey;
  private Instant expiresAt;
  private int resendCount = 0;
  private Instant lastResendAt;
  private Instant createdAt;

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

  public String getToken() {
    return token;
  }

  public void setToken(final String token) {
    this.token = token;
  }

  public String getTenantKey() {
    return tenantKey;
  }

  public void setTenantKey(final String tenantKey) {
    this.tenantKey = tenantKey;
  }

  public Instant getExpiresAt() {
    return expiresAt;
  }

  public void setExpiresAt(final Instant expiresAt) {
    this.expiresAt = expiresAt;
  }

  public int getResendCount() {
    return resendCount;
  }

  public void setResendCount(final int resendCount) {
    this.resendCount = resendCount;
  }

  public Instant getLastResendAt() {
    return lastResendAt;
  }

  public void setLastResendAt(final Instant lastResendAt) {
    this.lastResendAt = lastResendAt;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(final Instant createdAt) {
    this.createdAt = createdAt;
  }
}

