/**
 * Invitation vertical slice — signup by invitation and team joining for multi-tenant SaaS.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Send time-limited invitation emails to new or existing users</li>
 *   <li>Accept invitations: create user account (new) or verify identity (existing)</li>
 *   <li>Create {@code TenantMembership} and {@code TenantMemberAuthority} on acceptance</li>
 *   <li>Revoke pending invitations</li>
 *   <li>Expire stale invitations via {@link com.iqkv.foundation.iamservice.invitation.InvitationReaperJob}</li>
 * </ul>
 *
 * <p>The {@code tenant_invitations} table lives in the system schema ({@code public}) so tokens
 * can be resolved before tenant context is established.
 */

package com.iqkv.foundation.iamservice.invitation;
