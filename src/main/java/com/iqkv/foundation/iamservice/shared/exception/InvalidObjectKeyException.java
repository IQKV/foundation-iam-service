package com.iqkv.foundation.iamservice.shared.exception;

/**
 * Thrown when an S3 object key is malformed or does not belong to the requesting user.
 */
public class InvalidObjectKeyException extends RuntimeException {

  public InvalidObjectKeyException(final String message) {
    super(message);
  }

  public InvalidObjectKeyException(final String message, final Throwable cause) {
    super(message, cause);
  }
}
