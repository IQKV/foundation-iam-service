package com.iqkv.foundation.iamservice.tenant;

/**
 * Resolves the default tenant key for single-tenant mode.
 *
 * <p>The resolution follows a priority chain:
 * <ol>
 *   <li>Database row where {@code is_default = true}</li>
 *   <li>Insert a new tenant row with key {@code "platform"} and name {@code "Personal Workspace"}</li>
 * </ol>
 */
public interface DefaultTenantResolver {

  /**
   * Resolves the default tenant key using the priority chain described above.
   *
   * @return the default tenant key (never null)
   * @throws DefaultTenantResolutionException if resolution fails
   */
  String resolveDefaultTenantKey();
}
