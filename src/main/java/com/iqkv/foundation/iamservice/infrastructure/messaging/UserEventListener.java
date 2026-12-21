package com.iqkv.foundation.iamservice.infrastructure.messaging;

import com.iqkv.foundation.iamservice.infrastructure.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class UserEventListener {

  private static final Logger log = LoggerFactory.getLogger(UserEventListener.class);

  @RabbitListener(queues = RabbitMQConfig.USER_EVENTS_QUEUE)
  public void handleUserEvent(final UserEvent event) {
    log.info("Received user event: type={} userId={} email={}",
        event.getEventType(), event.getUserId(), event.getEmail());
  }
}
