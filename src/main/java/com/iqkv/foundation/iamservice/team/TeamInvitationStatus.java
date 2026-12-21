package com.iqkv.foundation.iamservice.team;

public enum TeamInvitationStatus {
  PENDING,
  ACCEPTED,
  REVOKED,
  EXPIRED;

  public boolean isTerminal() {
    return this == ACCEPTED || this == REVOKED || this == EXPIRED;
  }
}
