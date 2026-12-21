package com.iqkv.foundation.iamservice.shared.exception;

/**
 * Thrown when the password reset request rate limit is exceeded. Maps to HTTP 429.
 */
public class PasswordResetRateLimitException extends RuntimeException {

  private final long retryAfterSeconds;

  public PasswordResetRateLimitException(final long retryAfterSeconds) {
    super("Too many password reset requests. Retry after " + retryAfterSeconds + " seconds.");
    this.retryAfterSeconds = retryAfterSeconds;
  }

  public long getRetryAfterSeconds() {
    return retryAfterSeconds;
  }
}
