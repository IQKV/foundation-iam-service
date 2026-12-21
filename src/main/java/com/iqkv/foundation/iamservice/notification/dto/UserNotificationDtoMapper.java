package com.iqkv.foundation.iamservice.notification.dto;

import com.iqkv.foundation.iamservice.notification.UserNotification;

public final class UserNotificationDtoMapper {

  private UserNotificationDtoMapper() {
  }

  public static UserNotificationDtos.UserNotificationResponse toResponse(final UserNotification notification) {
    return new UserNotificationDtos.UserNotificationResponse(
        notification.getId(),
        notification.getType(),
        notification.getSeverity(),
        notification.getTitle(),
        notification.getMessage(),
        notification.getPayload(),
        notification.isRead(),
        notification.getCreatedAt(),
        notification.getReadAt()
    );
  }
}
