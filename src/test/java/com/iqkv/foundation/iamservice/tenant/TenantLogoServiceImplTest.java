/*
 * Copyright 2026 iQKV Foundation Team.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.iqkv.foundation.iamservice.tenant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.net.ConnectException;
import java.util.List;
import java.util.Optional;

import com.iqkv.foundation.iamservice.infrastructure.config.ObjectStorageConfigurationProperties;
import com.iqkv.foundation.iamservice.shared.exception.InvalidObjectKeyException;
import com.iqkv.foundation.iamservice.shared.exception.ObjectStorageUnavailableException;
import com.iqkv.foundation.iamservice.shared.exception.TenantNotFoundException;
import io.minio.MinioClient;
import io.minio.errors.InvalidResponseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("TenantLogoService Unit Tests")
class TenantLogoServiceImplTest {

  private static final String TENANT_KEY = "xk7f2b9a";

  @Mock
  private TenantMapper tenantMapper;
  @Mock
  private MinioClient minioClient;
  @Mock
  private MinioClient presigningMinioClient;

  private TenantLogoServiceImpl tenantLogoService;

  @BeforeEach
  void setUp() {
    final var upload = new ObjectStorageConfigurationProperties.Upload(5_242_880, 15,
        List.of("image/jpeg", "image/png"));
    final var props = new ObjectStorageConfigurationProperties(
        "http://minio:9000", "", "access", "secret", "iam-assets", "us-east-1", false, upload);
    tenantLogoService = new TenantLogoServiceImpl(tenantMapper, minioClient, presigningMinioClient, props);
  }

  @Test
  @DisplayName("Should throw TenantNotFoundException when tenant does not exist on initiateUpload")
  void shouldThrowTenantNotFoundOnInitiateUpload() {
    when(tenantMapper.findByTenantKey(TENANT_KEY)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> tenantLogoService.initiateUpload(TENANT_KEY))
        .isInstanceOf(TenantNotFoundException.class);
  }

  @Test
  @DisplayName("Should throw ObjectStorageUnavailableException when MinIO returns InvalidResponseException")
  void shouldThrowStorageUnavailableOnInvalidResponse() throws Exception {
    when(tenantMapper.findByTenantKey(TENANT_KEY)).thenReturn(Optional.of(buildTenant()));
    when(presigningMinioClient.getPresignedObjectUrl(any()))
        .thenThrow(new InvalidResponseException(200, "text/xml", "unexpected", "objectKey"));

    assertThatThrownBy(() -> tenantLogoService.initiateUpload(TENANT_KEY))
        .isInstanceOf(ObjectStorageUnavailableException.class);
  }

  @Test
  @DisplayName("Should throw ObjectStorageUnavailableException when MinIO is unreachable (ConnectException)")
  void shouldThrowStorageUnavailableOnConnectException() throws Exception {
    when(tenantMapper.findByTenantKey(TENANT_KEY)).thenReturn(Optional.of(buildTenant()));
    when(presigningMinioClient.getPresignedObjectUrl(any()))
        .thenThrow(new RuntimeException(new ConnectException("Connection refused")));

    assertThatThrownBy(() -> tenantLogoService.initiateUpload(TENANT_KEY))
        .isInstanceOf(ObjectStorageUnavailableException.class);
  }

  @Test
  @DisplayName("Should return presigned URL response when MinIO responds successfully")
  void shouldReturnPresignedUrlOnSuccess() throws Exception {
    when(tenantMapper.findByTenantKey(TENANT_KEY)).thenReturn(Optional.of(buildTenant()));
    when(presigningMinioClient.getPresignedObjectUrl(any())).thenReturn("http://minio:9000/iam-assets/logos/key");

    final var response = tenantLogoService.initiateUpload(TENANT_KEY);

    assertThat(response.presignedUploadUrl()).isEqualTo("http://minio:9000/iam-assets/logos/key");
    assertThat(response.objectKey()).startsWith("logos/" + TENANT_KEY + "/");
  }

  @Test
  @DisplayName("Should reject confirm when object key does not belong to the tenant")
  void shouldRejectForeignObjectKeyOnConfirm() {
    when(tenantMapper.findByTenantKey(TENANT_KEY)).thenReturn(Optional.of(buildTenant()));

    assertThatThrownBy(() -> tenantLogoService.confirmUpload(TENANT_KEY, "logos/other-tenant/1.jpg"))
        .isInstanceOf(InvalidObjectKeyException.class);
  }

  @Test
  @DisplayName("Should persist and return the public logo URL when confirm succeeds")
  void shouldConfirmUpload() {
    when(tenantMapper.findByTenantKey(TENANT_KEY)).thenReturn(Optional.of(buildTenant()));
    final var objectKey = "logos/" + TENANT_KEY + "/1700000000000.jpg";

    final var response = tenantLogoService.confirmUpload(TENANT_KEY, objectKey);

    assertThat(response.logoUrl()).isEqualTo("http://minio:9000/iam-assets/" + objectKey);
    verify(tenantMapper).updateLogoUrl(TENANT_KEY, response.logoUrl());
  }

  @Test
  @DisplayName("Should clear logo and delete the object when a logo exists")
  void shouldDeleteExistingLogo() throws Exception {
    final var tenant = buildTenant();
    tenant.setLogoUrl("http://minio:9000/iam-assets/logos/" + TENANT_KEY + "/1.jpg");
    when(tenantMapper.findByTenantKey(TENANT_KEY)).thenReturn(Optional.of(tenant));

    tenantLogoService.deleteLogo(TENANT_KEY);

    verify(minioClient).removeObject(any());
    verify(tenantMapper).updateLogoUrl(TENANT_KEY, null);
  }

  @Test
  @DisplayName("Should be a no-op when deleting a tenant without a logo")
  void shouldNoOpDeleteWhenNoLogo() {
    when(tenantMapper.findByTenantKey(TENANT_KEY)).thenReturn(Optional.of(buildTenant()));

    tenantLogoService.deleteLogo(TENANT_KEY);

    verify(tenantMapper, never()).updateLogoUrl(any(), any());
    verifyNoInteractions(minioClient);
  }

  @Test
  @DisplayName("Should return the logo URL for the tenant")
  void shouldReturnLogo() {
    final var tenant = buildTenant();
    tenant.setLogoUrl("http://minio:9000/iam-assets/logos/" + TENANT_KEY + "/1.jpg");
    when(tenantMapper.findByTenantKey(TENANT_KEY)).thenReturn(Optional.of(tenant));

    final var response = tenantLogoService.getLogo(TENANT_KEY);

    assertThat(response.logoUrl()).isEqualTo("http://minio:9000/iam-assets/logos/" + TENANT_KEY + "/1.jpg");
  }

  private Tenant buildTenant() {
    final var tenant = new Tenant();
    tenant.setTenantKey(TENANT_KEY);
    tenant.setName("Test Tenant");
    return tenant;
  }
}
