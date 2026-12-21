package com.iqkv.foundation.iamservice.shared.exception;

/**
 * Thrown when a login attempt is made by a user whose account is not in ACTIVE status
 * (e.g. SUSPENDED, LOCKED, DELETED). Maps to HTTP 403.
 */
public class AccountNotActiveException extends RuntimeException {

  public AccountNotActiveException() {
    super("Account is not active");
  }
}
