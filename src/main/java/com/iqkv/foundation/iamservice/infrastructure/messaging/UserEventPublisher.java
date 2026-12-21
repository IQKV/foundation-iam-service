package com.iqkv.foundation.iamservice.infrastructure.messaging;

import java.time.Instant;

import com.iqkv.foundation.iamservice.infrastructure.config.RabbitMQConfig;
import com.iqkv.foundation.iamservice.user.User;
import org.springframework.stereotype.Component;

@Component
public class UserEventPublisher {

  private final MessagingService messagingService;

  public UserEventPublisher(final MessagingService messagingService) {
    this.messagingService = messagingService;
  }

  public void publishUserCreated(final User user) {
    final var event = new UserEvent(user.getId(), null, user.getEmail(),
        UserEvent.EventType.USER_CREATED, Instant.now());
    messagingService.publishUserEvent(event, RabbitMQConfig.ROUTING_USER_CREATED);
  }

  public void publishUserUpdated(final User user) {
    final var event = new UserEvent(user.getId(), null, user.getEmail(),
        UserEvent.EventType.USER_UPDATED, Instant.now());
    messagingService.publishUserEvent(event, RabbitMQConfig.ROUTING_USER_UPDATED);
  }

  public void publishUserDeleted(final User user) {
    final var event = new UserEvent(user.getId(), null, user.getEmail(),
        UserEvent.EventType.USER_DELETED, Instant.now());
    messagingService.publishUserEvent(event, RabbitMQConfig.ROUTING_USER_DELETED);
  }

  public void publishUserRemoved(final User user, final String tenantKey) {
    final var event = new UserEvent(user.getId(), tenantKey, user.getEmail(),
        UserEvent.EventType.USER_REMOVED, Instant.now());
    messagingService.publishUserEvent(event, RabbitMQConfig.ROUTING_USER_REMOVED);
  }

  public void publishUserStatusChanged(final User user, final String newStatus) {
    final var event = new UserEvent(user.getId(), null, user.getEmail(),
        UserEvent.EventType.USER_STATUS_CHANGED, Instant.now());
    event.setNewStatus(newStatus);
    messagingService.publishUserStatusChanged(event);
  }

  public void publishUserUnlocked(final User user) {
    final var event = new UserEvent(user.getId(), null, user.getEmail(),
        UserEvent.EventType.USER_UNLOCKED, Instant.now());
    messagingService.publishUserUnlocked(event);
  }

  public void publishUserBanned(final User user, final String scope, final String tenantKey, final String reason) {
    final var event = new UserEvent(user.getId(), tenantKey, user.getEmail(),
        UserEvent.EventType.USER_BANNED, Instant.now());
    event.setBanScope(scope);
    event.setBanReason(reason);
    messagingService.publishUserBanned(event);
  }

  public void publishUserUnbanned(final User user, final String scope, final String tenantKey) {
    final var event = new UserEvent(user.getId(), tenantKey, user.getEmail(),
        UserEvent.EventType.USER_UNBANNED, Instant.now());
    event.setBanScope(scope);
    messagingService.publishUserUnbanned(event);
  }
}
