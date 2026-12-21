package com.iqkv.foundation.iamservice.shared.exception;

public class TeamNotFoundException extends ResourceNotFoundException {

  public TeamNotFoundException() {
    super("Team not found");
  }

  public TeamNotFoundException(final String message) {
    super(message);
  }
}
