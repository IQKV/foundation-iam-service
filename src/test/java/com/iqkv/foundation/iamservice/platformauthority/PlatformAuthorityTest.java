package com.iqkv.foundation.iamservice.platformauthority;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("PlatformAuthority Tests")
class PlatformAuthorityTest {

  @Test
  @DisplayName("Should get and set all fields")
  void shouldGetAndSetAllFields() {
    PlatformAuthority platformAuthority = new PlatformAuthority();
    UUID id = UUID.randomUUID();
    UUID userId = UUID.randomUUID();
    String authority = "PLATFORM_ADMIN";
    Instant grantedAt = Instant.now();
    String grantedBy = "system";

    platformAuthority.setId(id);
    platformAuthority.setUserId(userId);
    platformAuthority.setRole(authority);
    platformAuthority.setGrantedAt(grantedAt);
    platformAuthority.setGrantedBy(grantedBy);

    assertThat(platformAuthority.getId()).isEqualTo(id);
    assertThat(platformAuthority.getUserId()).isEqualTo(userId);
    assertThat(platformAuthority.getRole()).isEqualTo(authority);
    assertThat(platformAuthority.getGrantedAt()).isEqualTo(grantedAt);
    assertThat(platformAuthority.getGrantedBy()).isEqualTo(grantedBy);
  }
}
