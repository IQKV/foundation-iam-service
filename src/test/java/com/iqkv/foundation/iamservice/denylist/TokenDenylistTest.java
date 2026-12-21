package com.iqkv.foundation.iamservice.denylist;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("TokenDenylist Tests")
class TokenDenylistTest {

  @Test
  @DisplayName("Should get and set all fields")
  void shouldGetAndSetAllFields() {
    TokenDenylist denylist = new TokenDenylist();
    UUID id = UUID.randomUUID();
    String jti = "test-jti";
    UUID userId = UUID.randomUUID();
    Instant expiresAt = Instant.now().plusSeconds(3600);
    Instant createdAt = Instant.now();

    denylist.setId(id);
    denylist.setJti(jti);
    denylist.setUserId(userId);
    denylist.setExpiresAt(expiresAt);
    denylist.setCreatedAt(createdAt);

    assertThat(denylist.getId()).isEqualTo(id);
    assertThat(denylist.getJti()).isEqualTo(jti);
    assertThat(denylist.getUserId()).isEqualTo(userId);
    assertThat(denylist.getExpiresAt()).isEqualTo(expiresAt);
    assertThat(denylist.getCreatedAt()).isEqualTo(createdAt);
  }
}
