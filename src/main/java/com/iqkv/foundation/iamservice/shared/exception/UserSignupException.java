package com.iqkv.foundation.iamservice.shared.exception;

public class UserSignupException extends RuntimeException {

  public UserSignupException(final String message) {
    super(message);
  }

  public UserSignupException(final String message, final Throwable cause) {
    super(message, cause);
  }
}
