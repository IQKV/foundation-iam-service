package com.iqkv.foundation.iamservice.user;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("UserWithOrganizations Tests")
class UserWithOrganizationsTest {

  @Test
  @DisplayName("Should get and set all fields")
  void shouldGetAndSetAllFields() {
    UserWithOrganizations user = new UserWithOrganizations();
    UUID id = UUID.randomUUID();
    String email = "test@example.com";
    String firstName = "John";
    String lastName = "Doe";
    AccountStatus status = AccountStatus.ACTIVE;
    boolean emailVerified = true;
    String locale = "en-US";
    String avatarUrl = "http://example.com/avatar.jpg";
    LocalDateTime createdAt = LocalDateTime.now();
    LocalDateTime updatedAt = LocalDateTime.now();
    List<String> organizations = List.of("Test Tenant");
    List<String> membershipAuthorities = List.of("MEMBER");

    user.setId(id);
    user.setEmail(email);
    user.setFirstName(firstName);
    user.setLastName(lastName);
    user.setStatus(status);
    user.setEmailVerified(emailVerified);
    user.setLocale(locale);
    user.setAvatarUrl(avatarUrl);
    user.setCreatedAt(createdAt);
    user.setUpdatedAt(updatedAt);
    user.setOrganizations(organizations);
    user.setMembershipAuthorities(membershipAuthorities);

    assertThat(user.getId()).isEqualTo(id);
    assertThat(user.getEmail()).isEqualTo(email);
    assertThat(user.getFirstName()).isEqualTo(firstName);
    assertThat(user.getLastName()).isEqualTo(lastName);
    assertThat(user.getStatus()).isEqualTo(status);
    assertThat(user.isEmailVerified()).isTrue();
    assertThat(user.getLocale()).isEqualTo(locale);
    assertThat(user.getAvatarUrl()).isEqualTo(avatarUrl);
    assertThat(user.getCreatedAt()).isEqualTo(createdAt);
    assertThat(user.getUpdatedAt()).isEqualTo(updatedAt);
    assertThat(user.getOrganizations()).isEqualTo(organizations);
    assertThat(user.getMembershipAuthorities()).isEqualTo(membershipAuthorities);
  }
}
