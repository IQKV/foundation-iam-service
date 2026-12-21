package com.iqkv.foundation.iamservice.shared.exception;

public final class SchemaProvisioningException extends TenantManagementException {

  public SchemaProvisioningException(final String message) {
    super(message);
  }

  public SchemaProvisioningException(final String message, final Throwable cause) {
    super(message, cause);
  }
}
