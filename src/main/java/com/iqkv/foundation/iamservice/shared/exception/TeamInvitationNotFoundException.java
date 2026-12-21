package com.iqkv.foundation.iamservice.shared.exception;

public class TeamInvitationNotFoundException extends ResourceNotFoundException {

  public TeamInvitationNotFoundException() {
    super("Team invitation not found or no longer valid");
  }

  public TeamInvitationNotFoundException(final String message) {
    super(message);
  }
}
