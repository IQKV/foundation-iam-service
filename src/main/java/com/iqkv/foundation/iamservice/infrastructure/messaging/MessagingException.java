package com.iqkv.foundation.iamservice.infrastructure.messaging;

public class MessagingException extends RuntimeException {

  public MessagingException(final String message, final Throwable cause) {
    super(message, cause);
  }
}
