package com.iqkv.foundation.iamservice.tenant;

/**
 * Thrown when the default tenant key cannot be resolved.
 */
public class DefaultTenantResolutionException extends RuntimeException {

  public DefaultTenantResolutionException(final String message) {
    super(message);
  }

  public DefaultTenantResolutionException(final String message, final Throwable cause) {
    super(message, cause);
  }
}
