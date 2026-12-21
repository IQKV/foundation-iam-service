package com.iqkv.foundation.iamservice.shared.exception;

public final class TenantAlreadyExistsException extends TenantManagementException {

  public TenantAlreadyExistsException(final String message) {
    super(message);
  }
}
