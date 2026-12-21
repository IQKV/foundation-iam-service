package com.iqkv.foundation.iamservice.shared.exception;

import java.util.UUID;

public class MembershipNotFoundException extends ResourceNotFoundException {

  private final UUID userId;
  private final String tenantKey;

  public MembershipNotFoundException(final UUID userId, final String tenantKey) {
    super("No membership found for user " + userId + " in tenant " + tenantKey);
    this.userId = userId;
    this.tenantKey = tenantKey;
  }

  public MembershipNotFoundException(final String message) {
    super(message);
    this.userId = null;
    this.tenantKey = null;
  }

  public UUID getUserId() {
    return userId;
  }

  public String getTenantKey() {
    return tenantKey;
  }
}
