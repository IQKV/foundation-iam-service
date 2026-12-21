package com.iqkv.foundation.iamservice.invitation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("InvitationStatus Tests")
class InvitationStatusTest {

  @Test
  @DisplayName("Should have all expected statuses")
  void shouldHaveAllExpectedStatuses() {
    var statuses = InvitationStatus.values();

    assertThat(statuses).contains(
        InvitationStatus.PENDING,
        InvitationStatus.ACCEPTED,
        InvitationStatus.REVOKED,
        InvitationStatus.EXPIRED
    );
  }

  @Test
  @DisplayName("Should convert from string")
  void shouldConvertFromString() {
    var pending = InvitationStatus.valueOf("PENDING");
    var accepted = InvitationStatus.valueOf("ACCEPTED");

    assertThat(pending).isEqualTo(InvitationStatus.PENDING);
    assertThat(accepted).isEqualTo(InvitationStatus.ACCEPTED);
  }
}
