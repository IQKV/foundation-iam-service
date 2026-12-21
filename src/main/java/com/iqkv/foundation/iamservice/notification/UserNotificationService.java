package com.iqkv.foundation.iamservice.notification;

import java.util.UUID;

import com.iqkv.foundation.iamservice.notification.dto.UserNotificationDtos;

public interface UserNotificationService {

  UserNotificationDtos.UserNotificationListResponse getNotifications(UUID userId, int limit, int offset, Boolean isRead);

  void markAsRead(UUID userId, UUID notificationId);

  void markAllAsRead(UUID userId);

  void createNotification(UserNotification notification);

  long countUnread(UUID userId);

  void deleteNotification(UUID userId, UUID notificationId);

  void deleteAllNotifications(UUID userId);

}
