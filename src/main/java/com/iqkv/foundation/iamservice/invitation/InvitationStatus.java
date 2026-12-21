package com.iqkv.foundation.iamservice.invitation;

/**
 * Lifecycle states for a {@link TenantInvitation}.
 *
 * <pre>
 *   PENDING ──▶ ACCEPTED  (invitee completes signup or join)
 *           ──▶ REVOKED   (inviter or TENANT_OWNER cancels)
 *           ──▶ EXPIRED   (reaper job, TTL exceeded)
 * </pre>
 * <p>
 * Transitions from ACCEPTED, REVOKED, or EXPIRED are not allowed.
 * A new invitation record must be created to re-invite.
 */
public enum InvitationStatus {
  PENDING,
  ACCEPTED,
  REVOKED,
  EXPIRED
}
