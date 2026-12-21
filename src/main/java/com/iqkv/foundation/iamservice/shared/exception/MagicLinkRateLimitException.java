package com.iqkv.foundation.iamservice.shared.exception;

public class MagicLinkRateLimitException extends RuntimeException {

  private final long retryAfterSeconds;

  public MagicLinkRateLimitException(final long retryAfterSeconds) {
    super("Too many magic link requests. Please try again in " + retryAfterSeconds + " seconds.");
    this.retryAfterSeconds = retryAfterSeconds;
  }

  public long getRetryAfterSeconds() {
    return retryAfterSeconds;
  }
}

