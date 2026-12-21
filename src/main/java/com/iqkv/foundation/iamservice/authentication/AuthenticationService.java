package com.iqkv.foundation.iamservice.authentication;

import java.util.List;
import java.util.UUID;

import com.iqkv.foundation.iamservice.authentication.dto.AuthenticationDtos;

public interface AuthenticationService {

  AuthenticationDtos.TokenResponse signIn(AuthenticationDtos.SignInRequest request);

  /**
   * Platform admin sign-in. No tenant context required.
   * Authenticates the user globally and loads authorities exclusively from {@code platform_authorities}.
   * Returns 403 if the user has no platform-level authortities.
   */
  AuthenticationDtos.TokenResponse adminSignIn(AuthenticationDtos.SignInRequest request);

  AuthenticationDtos.TokenResponse refresh(AuthenticationDtos.RefreshTokenRequest request);

  /**
   * Platform admin token refresh. No tenant context required.
   * Validates the refresh token, re-loads platform authorities, and issues a new token pair.
   * Returns 401 if the token is invalid or expired, 403 if the user no longer has platform authorities.
   */
  AuthenticationDtos.TokenResponse adminRefresh(AuthenticationDtos.RefreshTokenRequest request);

  void signOut(String jti, String userId, String expiresAt);

  void signOutAll(String userId, String jti, String expiresAt);

  AuthenticationDtos.ValidateTokenResponse validateToken(String token);

  List<AuthenticationDtos.TenantMembershipSummary> listUserTenants(String email, String password);

  AuthenticationDtos.TokenResponse exchangeTenant(UUID userId, String tenantKey);

  void verifyEmail(String token);

  void resendVerification(String email);

  /**
   * Returns the provisioning status of a tenant by its key.
   * Used by the public post-signup polling endpoint — no authentication required.
   *
   * @param tenantKey the tenant's unique key
   * @return the current status string: PROVISIONING, ACTIVE, or PROVISIONING_FAILED
   */
  String getProvisioningStatus(String tenantKey);
}
