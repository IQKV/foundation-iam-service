package com.iqkv.foundation.iamservice.shared.exception;

/**
 * Thrown when the email verification resend rate limit is exceeded. Maps to HTTP 429.
 */
public class VerificationRateLimitException extends RuntimeException {

  private final long retryAfterSeconds;

  public VerificationRateLimitException(final long retryAfterSeconds) {
    super("Too many verification requests. Retry after " + retryAfterSeconds + " seconds.");
    this.retryAfterSeconds = retryAfterSeconds;
  }

  public long getRetryAfterSeconds() {
    return retryAfterSeconds;
  }
}
