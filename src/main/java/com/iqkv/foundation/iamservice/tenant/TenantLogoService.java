package com.iqkv.foundation.iamservice.tenant;

import com.iqkv.foundation.iamservice.tenant.dto.TenantDtos;

/**
 * Service for managing the publicly reachable company logo of a tenant/organization.
 *
 * <p>Provides a two-phase upload flow mirroring {@link com.iqkv.foundation.iamservice.user.AvatarService}:
 * <ol>
 *   <li><b>Initiate</b> — generates a presigned PUT URL for direct client upload to S3.</li>
 *   <li><b>Confirm</b> — persists the public logo URL in the database after successful upload.</li>
 * </ol>
 *
 * <p>Logos are stored in the configured bucket with the key pattern:
 * {@code logos/{tenantKey}/{timestamp}.jpg}.
 */
public interface TenantLogoService {

  /**
   * Initiates a company logo upload by generating a presigned PUT URL.
   *
   * <p>The client receives a temporary URL (valid for 15 minutes) to upload
   * the logo file directly to S3. The object key is generated server-side
   * to prevent path traversal and ensure consistent naming.
   *
   * @param tenantKey the tenant's unique key
   * @return response containing the presigned URL and object key
   * @throws com.iqkv.foundation.iamservice.shared.exception.TenantNotFoundException if no tenant exists with the given key
   */
  TenantDtos.LogoUploadInitResponse initiateUpload(String tenantKey);

  /**
   * Confirms a successful logo upload and persists the URL.
   *
   * <p>After the client uploads the file to S3 using the presigned URL,
   * this method validates the object key and updates the tenant's
   * {@code logo_url} field. If the tenant already has a logo, the old
   * object is deleted from S3.
   *
   * @param tenantKey the tenant's unique key
   * @param objectKey the S3 object key returned from {@link #initiateUpload}
   * @return response containing the public logo URL
   * @throws com.iqkv.foundation.iamservice.shared.exception.TenantNotFoundException    if no tenant exists with the given key
   * @throws com.iqkv.foundation.iamservice.shared.exception.InvalidObjectKeyException  if the object key is malformed or does not belong to the tenant
   */
  TenantDtos.LogoResponse confirmUpload(String tenantKey, String objectKey);

  /**
   * Deletes the tenant's company logo from both S3 and the database.
   *
   * <p>Sets {@code logo_url} to {@code null} and removes the object from S3.
   * If the tenant has no logo, this method is a no-op.
   *
   * @param tenantKey the tenant's unique key
   * @throws com.iqkv.foundation.iamservice.shared.exception.TenantNotFoundException if no tenant exists with the given key
   */
  void deleteLogo(String tenantKey);

  /**
   * Returns the publicly reachable company logo URL for the given tenant.
   *
   * <p>Used by the public logo endpoint so anonymous surfaces (signin page,
   * transactional emails) can render company branding.
   *
   * @param tenantKey the tenant's unique key
   * @return response containing the logo URL, or a null URL when no logo is set
   * @throws com.iqkv.foundation.iamservice.shared.exception.TenantNotFoundException if no tenant exists with the given key
   */
  TenantDtos.LogoResponse getLogo(String tenantKey);
}
