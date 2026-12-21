package com.iqkv.foundation.iamservice.security;

/**
 * Constants for JWT claim names used throughout the IAM service.
 * All JWT claim access must use these constants — never raw strings.
 */
public final class JwtClaimNames {

  public static final String SUB = "sub";
  public static final String ISS = "iss";
  public static final String IAT = "iat";
  public static final String EXP = "exp";
  public static final String JTI = "jti";
  public static final String TYPE = "type";
  public static final String USER_ID = "user_id";
  public static final String EMAIL = "email";
  public static final String FIRST_NAME = "first_name";
  public static final String LAST_NAME = "last_name";
  public static final String TENANT_ID = "tenant_id";
  public static final String AUTHORITIES = "authorities";
  public static final String EMAIL_VERIFIED = "email_verified";
  public static final String PLAN_CODE = "plan_code";
  public static final String ONBOARDING_COMPLETED = "onboarding_completed";
  public static final String PROFILE_COMPLETED = "profile_completed";
  /**
   * List of team UUIDs (as strings) the user is an active member of.
   * Only present in platform-tenant access tokens; absent in company-tenant and admin tokens.
   * Consumers use this to enforce team-scoped visibility in t_platform data without
   * a cross-service call on the hot read path.
   */
  public static final String TEAM_IDS = "team_ids";

  public static final String TYPE_ACCESS = "access";
  public static final String TYPE_REFRESH = "refresh";

  public static final String ISSUER = "foundation-iam-service";

  private JwtClaimNames() {
  }
}
