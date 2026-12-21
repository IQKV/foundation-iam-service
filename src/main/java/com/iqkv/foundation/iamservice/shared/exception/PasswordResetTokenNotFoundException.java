package com.iqkv.foundation.iamservice.shared.exception;

/**
 * Thrown when a password reset token is not found or already consumed. Maps to HTTP 400.
 */
public class PasswordResetTokenNotFoundException extends RuntimeException {

  public PasswordResetTokenNotFoundException() {
    super("Invalid or expired password reset token");
  }
}
