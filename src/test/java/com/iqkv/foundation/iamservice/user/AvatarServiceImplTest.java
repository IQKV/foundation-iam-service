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

package com.iqkv.foundation.iamservice.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.net.ConnectException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.iqkv.foundation.iamservice.infrastructure.config.ObjectStorageConfigurationProperties;
import com.iqkv.foundation.iamservice.shared.exception.ObjectStorageUnavailableException;
import com.iqkv.foundation.iamservice.shared.exception.UserNotFoundException;
import io.minio.MinioClient;
import io.minio.errors.InvalidResponseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("AvatarService Unit Tests")
class AvatarServiceImplTest {

  @Mock
  private UserMapper userMapper;
  @Mock
  private MinioClient minioClient;
  @Mock
  private MinioClient presigningMinioClient;

  private AvatarServiceImpl avatarService;

  @BeforeEach
  void setUp() {
    final var upload = new ObjectStorageConfigurationProperties.Upload(5_242_880, 15,
        List.of("image/jpeg", "image/png"));
    final var props = new ObjectStorageConfigurationProperties(
        "http://minio:9000", "", "access", "secret", "avatars", "us-east-1", false, upload);
    avatarService = new AvatarServiceImpl(userMapper, minioClient, presigningMinioClient, props);
  }

  @Test
  @DisplayName("Should throw UserNotFoundException when user does not exist on initiateUpload")
  void shouldThrowUserNotFoundOnInitiateUpload() {
    final var userId = UUID.randomUUID();
    when(userMapper.findById(userId)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> avatarService.initiateUpload(userId))
        .isInstanceOf(UserNotFoundException.class);
  }

  @Test
  @DisplayName("Should throw ObjectStorageUnavailableException when MinIO returns InvalidResponseException")
  void shouldThrowStorageUnavailableOnInvalidResponse() throws Exception {
    final var userId = UUID.randomUUID();
    when(userMapper.findById(userId)).thenReturn(Optional.of(buildUser(userId)));
    when(presigningMinioClient.getPresignedObjectUrl(any()))
        .thenThrow(new InvalidResponseException(200, "text/xml", "unexpected", "objectKey"));

    assertThatThrownBy(() -> avatarService.initiateUpload(userId))
        .isInstanceOf(ObjectStorageUnavailableException.class);
  }

  @Test
  @DisplayName("Should throw ObjectStorageUnavailableException when MinIO is unreachable (ConnectException)")
  void shouldThrowStorageUnavailableOnConnectException() throws Exception {
    final var userId = UUID.randomUUID();
    when(userMapper.findById(userId)).thenReturn(Optional.of(buildUser(userId)));
    when(presigningMinioClient.getPresignedObjectUrl(any()))
        .thenThrow(new RuntimeException(new ConnectException("Connection refused")));

    assertThatThrownBy(() -> avatarService.initiateUpload(userId))
        .isInstanceOf(ObjectStorageUnavailableException.class);
  }

  @Test
  @DisplayName("Should throw ObjectStorageUnavailableException when MinIO throws an unexpected exception")
  void shouldThrowStorageUnavailableOnUnexpectedException() throws Exception {
    final var userId = UUID.randomUUID();
    when(userMapper.findById(userId)).thenReturn(Optional.of(buildUser(userId)));
    when(presigningMinioClient.getPresignedObjectUrl(any()))
        .thenThrow(new RuntimeException("unexpected"));

    assertThatThrownBy(() -> avatarService.initiateUpload(userId))
        .isInstanceOf(ObjectStorageUnavailableException.class);
  }

  @Test
  @DisplayName("Should return presigned URL response when MinIO responds successfully")
  void shouldReturnPresignedUrlOnSuccess() throws Exception {
    final var userId = UUID.randomUUID();
    when(userMapper.findById(userId)).thenReturn(Optional.of(buildUser(userId)));
    when(presigningMinioClient.getPresignedObjectUrl(any())).thenReturn("http://minio:9000/avatars/key");

    final var response = avatarService.initiateUpload(userId);

    assertThat(response.presignedUploadUrl()).isEqualTo("http://minio:9000/avatars/key");
    assertThat(response.objectKey()).startsWith("avatars/" + userId + "/");
  }

  private User buildUser(final UUID id) {
    final var user = new User();
    user.setId(id);
    user.setEmail("user@example.com");
    return user;
  }
}
