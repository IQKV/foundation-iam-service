package com.iqkv.foundation.iamservice.shared.exception;

/**
 * Thrown when the object storage service (MinIO / S3) is unreachable or returns an invalid response.
 */
public class ObjectStorageUnavailableException extends RuntimeException {

  public ObjectStorageUnavailableException(final String message, final Throwable cause) {
    super(message, cause);
  }
}
