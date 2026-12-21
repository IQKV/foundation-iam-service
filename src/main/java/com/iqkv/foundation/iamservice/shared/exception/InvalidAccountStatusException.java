package com.iqkv.foundation.iamservice.shared.exception;

/**
 * Thrown when a client supplies an account status value that does not match
 * any constant in {@link com.iqkv.foundation.iamservice.user.AccountStatus}.
 *
 * <p>Maps to HTTP 400 Bad Request.
 */
public class InvalidAccountStatusException extends RuntimeException {

  public InvalidAccountStatusException(final String value, final String[] allowed) {
    super("Invalid account status: '" + value + "'. Allowed values: " + String.join(", ", allowed));
  }
}
