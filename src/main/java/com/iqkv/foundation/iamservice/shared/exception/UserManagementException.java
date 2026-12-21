package com.iqkv.foundation.iamservice.shared.exception;

public class UserManagementException extends RuntimeException {

  public UserManagementException(final String message) {
    super(message);
  }

  public UserManagementException(final String message, final Throwable cause) {
    super(message, cause);
  }
}
