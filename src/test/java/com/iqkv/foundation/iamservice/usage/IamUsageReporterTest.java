package com.iqkv.foundation.iamservice.usage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import java.time.Instant;
import java.util.Map;

import com.iqkv.foundation.iamservice.infrastructure.messaging.MessagingService;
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
    assertThat(event.metric()).isEqualTo(IamMetricKeys.PLATFORM_MEMBERS);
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
        "event-1", SubjectType.USER, "user-1", IamMetricKeys.PLATFORM_MEMBERS,
        UsageEventKind.SNAPSHOT, 5L, MetricUnit.COUNT, Instant.now(), "test", Map.of());

    // Act
    reporter.report(event);

    // Assert
    verify(messagingService).publishUsageReported(event);
  }
}
