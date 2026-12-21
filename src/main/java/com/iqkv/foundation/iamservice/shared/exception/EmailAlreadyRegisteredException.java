package com.iqkv.foundation.iamservice.shared.exception;

public class EmailAlreadyRegisteredException extends RuntimeException {

  public EmailAlreadyRegisteredException(final String message) {
    super(message);
  }
}
