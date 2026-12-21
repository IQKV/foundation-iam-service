package com.iqkv.foundation.iamservice.tenant;

/**
 * Strategy interface for mode-specific tenant bootstrap actions performed at application startup.
 *
 * <p>Implementations are selected via {@code @ConditionalOnProperty} based on
 * {@code iqkv.platform.rollout-mode}:
 * <ul>
 *   <li>{@link MultiTenantBootstrapStrategy} — no-op for {@code MULTI_TENANT} mode</li>
 *   <li>{@link SingleTenantBootstrapStrategy} — provisions the default tenant for {@code SINGLE_TENANT} mode</li>
 * </ul>
 */
public interface TenantBootstrapStrategy {

  /**
   * Performs startup bootstrap actions for the active rollout mode.
   * Called once during application startup via {@link org.springframework.boot.ApplicationRunner}.
   */
  void bootstrapOnStartup();
}
