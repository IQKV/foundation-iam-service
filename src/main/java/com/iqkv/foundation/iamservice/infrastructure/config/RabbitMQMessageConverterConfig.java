package com.iqkv.foundation.iamservice.infrastructure.config;

import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

/**
 * Configures RabbitMQ message serialization/deserialization using Jackson 3.x.
 *
 * <p>This replaces the default {@code SimpleMessageConverter} (which only supports
 * String, byte[], and Serializable) with {@link JacksonJsonMessageConverter} to
 * enable automatic JSON serialization of event POJOs.
 *
 * <p>Reuses the shared {@link JsonMapper} bean configured in {@link JacksonJsonMapperConfig}
 * to ensure consistent JSON handling across REST APIs and messaging.
 */
@Configuration
@ConditionalOnProperty(name = "iqkv.messaging.rabbitmq.enabled", havingValue = "true")
class RabbitMQMessageConverterConfig {

  /**
   * Jackson 3.x message converter for RabbitMQ.
   *
   * <p>Spring Boot auto-configures {@code RabbitTemplate} and {@code RabbitListenerContainerFactory}
   * to use this converter when present in the application context.
   *
   * @param jsonMapper the application's Jackson 3 JsonMapper
   * @return a message converter that serializes/deserializes messages as JSON
   */
  @Bean
  MessageConverter rabbitMessageConverter(final JsonMapper jsonMapper) {
    return new JacksonJsonMessageConverter(jsonMapper);
  }
}
