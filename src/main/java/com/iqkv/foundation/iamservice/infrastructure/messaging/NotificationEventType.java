package com.iqkv.foundation.iamservice.infrastructure.messaging;

public enum NotificationEventType {
  VERIFY_EMAIL,
  EMAIL_VERIFIED,
  PASSWORD_RESET_INITIATE,
  MAGIC_LINK_SENT,
  PASSWORD_RESET_CONFIRMED,
  INVITATION,
  /**
   * Sent to the new tenant owner after their tenant is created during multi-tenant signup.
   */
  TENANT_OWNER_WELCOME,
  /**
   * Sent to the invitee after they successfully accept a tenant invitation.
   */
  INVITATION_ACCEPTED,
  /**
   * Sent to the user after a successful self-service or admin-initiated password change.
   */
  PASSWORD_CHANGED,
  /**
   * Sent to a new member right after they join (SINGLE_TENANT signup or invitation-accepted new user).
   * Distinct from TENANT_OWNER_WELCOME (which targets the workspace creator) and
   * INVITATION_ACCEPTED (which is a membership-confirmation event).
   */
  MEMBER_WELCOME,
  /**
   * Sent to a user when they are banned (either globally or from a tenant).
   */
  USER_BANNED,
  /**
   * Sent to a user when they are unbanned (either globally or from a tenant).
   */
  USER_UNBANNED
}
