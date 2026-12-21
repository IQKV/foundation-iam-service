package com.iqkv.foundation.iamservice.shared.exception;

public class TenantSuspendedException extends RuntimeException {

  public TenantSuspendedException(final String message) {
    super(message);
  }
}
