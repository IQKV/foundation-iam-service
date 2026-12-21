package com.iqkv.foundation.iamservice.shared.exception;

/**
 * Thrown when an invitation token is not found, expired, or already used. Maps to HTTP 404.
 */
public class InvitationNotFoundException extends ResourceNotFoundException {

  public InvitationNotFoundException() {
    super("Invitation not found or no longer valid");
  }

  public InvitationNotFoundException(final String message) {
    super(message);
  }
}
