package com.iqkv.foundation.iamservice.shared.exception;

public final class InvalidTenantStateException extends TenantManagementException {

  public InvalidTenantStateException(final String message) {
    super(message);
  }
}
