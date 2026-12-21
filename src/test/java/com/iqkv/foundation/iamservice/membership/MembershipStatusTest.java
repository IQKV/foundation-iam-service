package com.iqkv.foundation.iamservice.membership;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("MembershipStatus Tests")
class MembershipStatusTest {

  @Test
  @DisplayName("Should have all expected statuses")
  void shouldHaveAllExpectedStatuses() {
    var statuses = MembershipStatus.values();

    assertThat(statuses).contains(
        MembershipStatus.ACTIVE,
        MembershipStatus.SUSPENDED,
        MembershipStatus.REMOVED
    );
  }

  @Test
  @DisplayName("Should convert from string")
  void shouldConvertFromString() {
    var active = MembershipStatus.valueOf("ACTIVE");
    var suspended = MembershipStatus.valueOf("SUSPENDED");

    assertThat(active).isEqualTo(MembershipStatus.ACTIVE);
    assertThat(suspended).isEqualTo(MembershipStatus.SUSPENDED);
  }
}
