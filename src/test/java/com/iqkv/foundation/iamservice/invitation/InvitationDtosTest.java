package com.iqkv.foundation.iamservice.invitation;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("InvitationDtos Tests")
class InvitationDtosTest {

  @Test
  @DisplayName("Should create SendInvitationRequest")
  void shouldCreateSendInvitationRequest() {
    var request = new InvitationDtos.SendInvitationRequest(
        "invitee@example.com",
        "ADMIN"
    );

    assertThat(request.email()).isEqualTo("invitee@example.com");
    assertThat(request.authority()).isEqualTo("ADMIN");
  }

  @Test
  @DisplayName("Should create AcceptInvitationRequest")
  void shouldCreateAcceptInvitationRequest() {
    var request = new InvitationDtos.AcceptInvitationRequest(
        "John",
        "Doe",
        "password123"
    );

    assertThat(request.firstName()).isEqualTo("John");
    assertThat(request.lastName()).isEqualTo("Doe");
    assertThat(request.password()).isEqualTo("password123");
  }

  @Test
  @DisplayName("Should create InvitationResponse")
  void shouldCreateInvitationResponse() {
    var invitationId = UUID.randomUUID();
    var expiresAt = Instant.now().plusSeconds(86400);
    var createdAt = Instant.now();
    var response = new InvitationDtos.InvitationResponse(
        invitationId,
        "tenant-key",
        "invitee@example.com",
        "MEMBER",
        "PENDING",
        expiresAt,
        createdAt
    );

    assertThat(response.invitationId()).isEqualTo(invitationId);
    assertThat(response.tenantKey()).isEqualTo("tenant-key");
    assertThat(response.email()).isEqualTo("invitee@example.com");
    assertThat(response.authority()).isEqualTo("MEMBER");
    assertThat(response.status()).isEqualTo("PENDING");
    assertThat(response.expiresAt()).isEqualTo(expiresAt);
    assertThat(response.createdAt()).isEqualTo(createdAt);
  }

  @Test
  @DisplayName("Should create InvitationPreviewResponse")
  void shouldCreateInvitationPreviewResponse() {
    var invitationId = UUID.randomUUID();
    var expiresAt = Instant.now().plusSeconds(86400);
    var response = new InvitationDtos.InvitationPreviewResponse(
        invitationId,
        "Test Tenant",
        "invitee@example.com",
        "ADMIN",
        expiresAt,
        true
    );

    assertThat(response.invitationId()).isEqualTo(invitationId);
    assertThat(response.tenantName()).isEqualTo("Test Tenant");
    assertThat(response.email()).isEqualTo("invitee@example.com");
    assertThat(response.authority()).isEqualTo("ADMIN");
    assertThat(response.expiresAt()).isEqualTo(expiresAt);
    assertThat(response.requiresSignup()).isTrue();
  }

  @Test
  @DisplayName("Should create AcceptInvitationResponse")
  void shouldCreateAcceptInvitationResponse() {
    var response = new InvitationDtos.AcceptInvitationResponse(
        "access-token",
        "refresh-token",
        "tenant-key"
    );

    assertThat(response.accessToken()).isEqualTo("access-token");
    assertThat(response.refreshToken()).isEqualTo("refresh-token");
    assertThat(response.tenantKey()).isEqualTo("tenant-key");
  }
}
