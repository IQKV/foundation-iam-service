package com.iqkv.foundation.iamservice.shared.exception;

/**
 * Thrown when the JWT type claim is not "refresh" during token refresh. Maps to HTTP 401.
 */
public class InvalidTokenTypeException extends RuntimeException {

  public InvalidTokenTypeException() {
    super("Invalid token type");
  }
}
