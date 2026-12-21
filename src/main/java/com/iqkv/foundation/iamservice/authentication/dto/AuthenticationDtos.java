package com.iqkv.foundation.iamservice.authentication.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public final class AuthenticationDtos {

  private AuthenticationDtos() {
  }

  public record SignInRequest(
      @Email @NotBlank String email,
      @NotBlank String password) {
  }

  public record SignInResponse(
      String accessToken,
      String refreshToken,
      String tenantKey) {
  }

  public record TokenResponse(
      String accessToken,
      String refreshToken,
      String tenantKey) {
  }

  public record RefreshTokenRequest(
      @NotBlank String refreshToken) {
  }

  public record ValidateTokenResponse(
      UUID userId,
      String email,
      String tenantId,
      List<String> authorities,
      List<String> teamIds) {
  }

  public record TenantDiscoveryRequest(
      @Email @NotBlank String email,
      @NotBlank String password) {
  }

  public record TenantMembershipSummary(
      String tenantKey,
      String tenantName,
      String membershipStatus,
      List<String> authorities,
      boolean isPersonal) {
  }

  public record TenantExchangeRequest(
      @NotBlank
      @Pattern(regexp = "^[a-zA-Z0-9]{8}$", message = "tenantKey must be 8-char alphanumeric")
      String tenantKey) {
  }

  public record VerifyEmailRequest(
      @NotBlank @Size(min = 64, max = 64) String token) {
  }

  public record ResendVerificationRequest(
      @Email @NotBlank String email) {
  }

  public record ForgotPasswordRequest(
      @Email @NotBlank String email) {
  }

  public record ResetPasswordRequest(
      @NotBlank @Size(min = 64, max = 64) String token,
      @Size(min = 8, max = 128) String newPassword) {
  }

  /**
   * Response for the public post-signup provisioning status polling endpoint.
   * Only exposes the tenant key and its current provisioning status.
   */
  public record SignupStatusResponse(
      String tenantKey,
      String tenantStatus) {
  }
}
