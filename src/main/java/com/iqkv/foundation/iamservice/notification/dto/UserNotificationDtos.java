package com.iqkv.foundation.iamservice.notification.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonRawValue;

public final class UserNotificationDtos {

  private UserNotificationDtos() {
  }

  public record UserNotificationResponse(
      UUID id,
      String type,
      String severity,
      String title,
      String message,
      @JsonRawValue String payload,
      boolean isRead,
      LocalDateTime createdAt,
      LocalDateTime readAt) {
  }

  public record UserNotificationListResponse(
      List<UserNotificationResponse> items,
      long totalElements,
      long unreadCount) {
  }

  public record UnreadCountResponse(long unreadCount) {
  }

  /**
   * Patch body for partial notification updates.
   * All fields are nullable — only non-null fields are applied.
   */
  public record NotificationPatchRequest(Boolean isRead) {
  }

  public record AnnouncementBroadcastResponse(
      UUID announcementId,
      String type,
      String severity,
      String title,
      String message,
      LocalDateTime createdAt) {
  }
}
