package com.iqkv.foundation.iamservice.lockout;

import java.time.Instant;
import java.util.UUID;

public class FailedLoginAttempt {

  private UUID id;
  private String email;
  private Instant attemptedAt;

  public UUID getId() {
    return id;
  }

  public void setId(final UUID id) {
    this.id = id;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(final String email) {
    this.email = email;
  }

  public Instant getAttemptedAt() {
    return attemptedAt;
  }

  public void setAttemptedAt(final Instant attemptedAt) {
    this.attemptedAt = attemptedAt;
  }
}
