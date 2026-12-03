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

package com.iqkv.foundation.iamservice.usage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import java.time.Instant;
import java.util.Map;

import com.iqkv.foundation.iamservice.infrastructure.messaging.MessagingService;
import com.iqkv.foundation.usage.spi.MetricKeys;
import com.iqkv.foundation.usage.spi.MetricUnit;
import com.iqkv.foundation.usage.spi.SubjectType;
import com.iqkv.foundation.usage.spi.UsageEventKind;
import com.iqkv.foundation.usage.spi.UsageReportedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("IamUsageReporter Unit Tests")
class IamUsageReporterTest {

  @Mock
  private MessagingService messagingService;

  private IamUsageReporter reporter;

  @BeforeEach
  void setUp() {
    reporter = new IamUsageReporter(messagingService);
  }

  @Test
  @DisplayName("Should publish a tenant member delta on the platform.members metric")
  void shouldPublishPositiveMemberDelta() {
    // Act
    reporter.reportMemberCountDelta("tenant-1", 1L);

    // Assert
    final var captor = ArgumentCaptor.forClass(UsageReportedEvent.class);
    verify(messagingService).publishUsageReported(captor.capture());
    final var event = captor.getValue();
    assertThat(event.eventId()).isNotBlank();
    assertThat(event.subjectType()).isEqualTo(SubjectType.TENANT);
    assertThat(event.subjectKey()).isEqualTo("tenant-1");
    assertThat(event.metric()).isEqualTo(MetricKeys.PLATFORM_MEMBERS);
    assertThat(event.kind()).isEqualTo(UsageEventKind.DELTA);
    assertThat(event.value()).isEqualTo(1L);
    assertThat(event.unit()).isEqualTo(MetricUnit.COUNT);
    assertThat(event.source()).isEqualTo("foundation-iam-service");
  }

  @Test
  @DisplayName("Should publish a negative delta when a member is removed")
  void shouldPublishNegativeMemberDelta() {
    // Act
    reporter.reportMemberCountDelta("tenant-1", -1L);

    // Assert
    final var captor = ArgumentCaptor.forClass(UsageReportedEvent.class);
    verify(messagingService).publishUsageReported(captor.capture());
    assertThat(captor.getValue().value()).isEqualTo(-1L);
  }

  @Test
  @DisplayName("Should delegate report to the messaging service unchanged")
  void shouldDelegateReport() {
    // Arrange
    final var event = new UsageReportedEvent(
        "event-1", SubjectType.USER, "user-1", MetricKeys.PLATFORM_MEMBERS,
        UsageEventKind.SNAPSHOT, 5L, MetricUnit.COUNT, Instant.now(), "test", Map.of());

    // Act
    reporter.report(event);

    // Assert
    verify(messagingService).publishUsageReported(event);
  }
}
