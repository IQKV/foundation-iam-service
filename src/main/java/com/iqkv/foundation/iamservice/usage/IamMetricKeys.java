package com.iqkv.foundation.iamservice.usage;

/**
 * Metric keys this service reports, as registered in the billing metering catalog
 * ({@code iqkv.usage.metrics}).
 *
 * <p>Held locally so adding a metric does not require a usage-SPI change; the values must match the
 * {@code namespace.key} strings declared in billing's configuration.
 */
public final class IamMetricKeys {

  /**
   * Number of members in a tenant ({@code platform.members}).
   */
  public static final String PLATFORM_MEMBERS = "platform.members";

  private IamMetricKeys() {
    // Utility class
  }
}
