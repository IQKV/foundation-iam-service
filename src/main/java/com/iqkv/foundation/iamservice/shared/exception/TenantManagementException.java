package com.iqkv.foundation.iamservice.shared.exception;

public sealed class TenantManagementException extends RuntimeException
    permits TenantAlreadyExistsException,
    TenantNotFoundException,
    SchemaProvisioningException,
    InvalidTenantStateException {

  protected TenantManagementException(final String message) {
    super(message);
  }

  protected TenantManagementException(final String message, final Throwable cause) {
    super(message, cause);
  }
}
