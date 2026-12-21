package com.iqkv.foundation.iamservice.notification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserNotificationMapper {

  void insert(UserNotification notification);

  void insertBatch(@Param("notifications") List<UserNotification> notifications);

  Optional<UserNotification> findById(@Param("id") UUID id);

  List<UserNotification> findAllByTargetUserId(@Param("targetUserId") UUID targetUserId,
                                               @Param("limit") int limit,
                                               @Param("offset") int offset,
                                               @Param("isRead") Boolean isRead);

  long countByTargetUserId(@Param("targetUserId") UUID targetUserId,
                           @Param("isRead") Boolean isRead);

  void markAsRead(@Param("id") UUID id, @Param("readAt") LocalDateTime readAt);

  void markAllAsRead(@Param("targetUserId") UUID targetUserId, @Param("readAt") LocalDateTime readAt);

  void deleteById(@Param("id") UUID id, @Param("targetUserId") UUID targetUserId);

  void deleteAllByTargetUserId(@Param("targetUserId") UUID targetUserId);

}
