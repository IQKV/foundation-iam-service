package com.iqkv.foundation.iamservice.user;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("AccountStatus Tests")
class AccountStatusTest {

  @Test
  @DisplayName("Should have all expected status values")
  void shouldHaveActiveStatus() {
    var statuses = AccountStatus.values();

    assertThat(statuses).containsExactlyInAnyOrder(
        AccountStatus.ACTIVE,
        AccountStatus.LOCKED,
        AccountStatus.SUSPENDED,
        AccountStatus.DELETED
    );
  }

  @Test
  @DisplayName("Should convert from string")
  void shouldConvertFromString() {
    assertThat(AccountStatus.valueOf("ACTIVE")).isEqualTo(AccountStatus.ACTIVE);
    assertThat(AccountStatus.valueOf("LOCKED")).isEqualTo(AccountStatus.LOCKED);
    assertThat(AccountStatus.valueOf("SUSPENDED")).isEqualTo(AccountStatus.SUSPENDED);
    assertThat(AccountStatus.valueOf("DELETED")).isEqualTo(AccountStatus.DELETED);
  }
}
