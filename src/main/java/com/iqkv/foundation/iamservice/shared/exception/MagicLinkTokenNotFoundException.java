package com.iqkv.foundation.iamservice.shared.exception;

public class MagicLinkTokenNotFoundException extends RuntimeException {

  public MagicLinkTokenNotFoundException() {
    super("Invalid or expired magic link token.");
  }
}

