package com.iqkv.foundation.iamservice.membership;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("TenantMemberAuthority Tests")
class TenantMemberAuthorityTest {

  @Test
  @DisplayName("Should get and set all fields")
  void shouldGetAndSetAllFields() {
    TenantMemberAuthority authority = new TenantMemberAuthority();
    UUID id = UUID.randomUUID();
    UUID membershipId = UUID.randomUUID();
    String authorityName = "MEMBER";

    authority.setId(id);
    authority.setMembershipId(membershipId);
    authority.setAuthority(authorityName);

    assertThat(authority.getId()).isEqualTo(id);
    assertThat(authority.getMembershipId()).isEqualTo(membershipId);
    assertThat(authority.getAuthority()).isEqualTo(authorityName);
  }
}
