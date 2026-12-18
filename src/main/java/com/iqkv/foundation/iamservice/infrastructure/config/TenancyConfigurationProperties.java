package com.iqkv.foundation.iamservice.infrastructure.config;

import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;

import com.iqkv.foundation.iamservice.shared.exception.InvalidPlatformModeException;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "iqkv.tenancy")
public record TenancyConfigurationProperties(
    @NotBlank String schemaPrefix,
    @NotBlank String defaultSchema,
    @NotNull Duration provisioningTimeout
) {

  /**
   * Validates configuration consistency and format constraints.
   * Called automatically after properties are bound.
   */
  @PostConstruct
  public void validate() {
    if (provisioningTimeout != null && (provisioningTimeout.isZero() || provisioningTimeout.isNegative())) {
      throw new InvalidPlatformModeException("provisioningTimeout must be a positive duration, got: " + provisioningTimeout);
    }
  }

}
