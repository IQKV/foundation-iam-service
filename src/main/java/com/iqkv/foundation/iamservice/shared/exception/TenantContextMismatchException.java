package com.iqkv.foundation.iamservice.shared.exception;

public class TenantContextMismatchException extends RuntimeException {

  public TenantContextMismatchException(final String message) {
    super(message);
  }
}
