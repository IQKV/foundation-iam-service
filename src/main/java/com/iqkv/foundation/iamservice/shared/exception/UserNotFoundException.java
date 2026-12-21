package com.iqkv.foundation.iamservice.shared.exception;

public class UserNotFoundException extends ResourceNotFoundException {

  public UserNotFoundException(final String message) {
    super(message);
  }

  public UserNotFoundException(final String message, final Throwable cause) {
    super(message, cause);
  }
}
