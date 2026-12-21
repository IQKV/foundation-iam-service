package com.iqkv.foundation.iamservice.shared.exception;

/**
 * Thrown when a login attempt is made by a user who is banned (either globally or from the specific tenant).
 * Maps to HTTP 403.
 */
public class AccountBannedException extends RuntimeException {

  public AccountBannedException() {
    super("Account is banned");
  }

  public AccountBannedException(final String message) {
    super(message);
  }
}
