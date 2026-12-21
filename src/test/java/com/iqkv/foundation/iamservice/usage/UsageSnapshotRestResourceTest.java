package com.iqkv.foundation.iamservice.usage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import com.iqkv.foundation.iamservice.membership.TenantMembershipMapper;
import com.iqkv.foundation.usage.spi.MetricUnit;
import com.iqkv.foundation.usage.spi.SubjectType;
import com.iqkv.foundation.usage.spi.UsageSnapshotRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("UsageSnapshotRestResource Unit Tests")
class UsageSnapshotRestResourceTest {

  @Mock
  private TenantMembershipMapper membershipMapper;

  private UsageSnapshotRestResource resource;

  @BeforeEach
  void setUp() {
    resource = new UsageSnapshotRestResource(membershipMapper);
  }

  @Test
  @DisplayName("Should report the current member count when no metric filter is given")
  void shouldReportMembersWhenNoMetricFilter() {
    // Arrange
    when(membershipMapper.countByTenantKey("tenant-1")).thenReturn(7L);

    // Act
    final var response = resource.snapshot(new UsageSnapshotRequest(SubjectType.TENANT, "tenant-1", List.of()));

    // Assert
    assertThat(response.snapshots()).hasSize(1);
    final var snapshot = response.snapshots().get(0);
    assertThat(snapshot.metric()).isEqualTo(IamMetricKeys.PLATFORM_MEMBERS);
    assertThat(snapshot.unit()).isEqualTo(MetricUnit.COUNT);
    assertThat(snapshot.value()).isEqualTo(7L);
    verify(membershipMapper).countByTenantKey("tenant-1");
  }

  @Test
  @DisplayName("Should report members when the filter names platform.members")
  void shouldReportMembersWhenMetricRequested() {
    // Arrange
    when(membershipMapper.countByTenantKey("tenant-1")).thenReturn(3L);

    // Act
    final var response = resource.snapshot(
        new UsageSnapshotRequest(SubjectType.TENANT, "tenant-1", List.of(IamMetricKeys.PLATFORM_MEMBERS)));

    // Assert
    assertThat(response.snapshots()).hasSize(1);
    assertThat(response.snapshots().get(0).value()).isEqualTo(3L);
  }

  @Test
  @DisplayName("Should omit the metric when the request filters to an unrelated metric")
  void shouldOmitWhenUnrelatedMetricRequested() {
    // Act
    final var response = resource.snapshot(
        new UsageSnapshotRequest(SubjectType.TENANT, "tenant-1", List.of("catalog.storage.bytes")));

    // Assert
    assertThat(response.snapshots()).isEmpty();
    verifyNoInteractions(membershipMapper);
  }

  @Test
  @DisplayName("Should report nothing for a non-tenant subject")
  void shouldReportNothingForUserSubject() {
    // Act
    final var response = resource.snapshot(
        new UsageSnapshotRequest(SubjectType.USER, "user-1", List.of()));

    // Assert
    assertThat(response.snapshots()).isEmpty();
    verifyNoInteractions(membershipMapper);
  }
}
