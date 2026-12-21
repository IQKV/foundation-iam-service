package com.iqkv.foundation.iamservice.invitation;

import java.util.List;
import java.util.UUID;

public interface InvitationService {

  /**
   * Creates and sends an invitation email.
   *
   * @param tenantKey target tenant
   * @param inviterId UUID of the user sending the invite (must be TENANT_OWNER or ADMIN)
   * @param request   email + authority
   * @return the created invitation summary
   */
  InvitationDtos.InvitationResponse sendInvitation(
      String tenantKey,
      UUID inviterId,
      InvitationDtos.SendInvitationRequest request);

  /**
   * Returns the invitation preview for the accept page.
   * Returns empty if the token is not found, expired, or already used — callers get 404.
   */
  InvitationDtos.InvitationPreviewResponse previewInvitation(String token);

  /**
   * Accepts an invitation.
   * Creates the user account if one does not exist, then creates the membership.
   *
   * @param token   the invitation token from the email link
   * @param request firstName/lastName/password (firstName+lastName required for new users)
   * @return a token pair scoped to the invited tenant
   */
  InvitationDtos.AcceptInvitationResponse acceptInvitation(
      String token,
      InvitationDtos.AcceptInvitationRequest request);

  /**
   * Revokes a PENDING invitation.
   * Only the inviter, a TENANT_OWNER, or an ADMIN of the tenant may revoke.
   *
   * @param tenantKey    tenant the invitation belongs to
   * @param invitationId invitation to revoke
   * @param requesterId  UUID of the user requesting revocation
   */
  void revokeInvitation(String tenantKey, UUID invitationId, UUID requesterId);

  /**
   * Lists all PENDING invitations for a tenant.
   * Caller must be TENANT_OWNER or ADMIN.
   */
  List<InvitationDtos.InvitationResponse> listInvitations(String tenantKey);

  // -------------------------------------------------------------------------
  // Platform admin operations (PLATFORM_ADMIN authority)
  // -------------------------------------------------------------------------

  InvitationDtos.PagedInvitationAdminResponse listInvitationsAdmin(InvitationDtos.InvitationListQuery query);

  InvitationDtos.InvitationCountResponse countInvitationsAdmin(InvitationDtos.InvitationListQuery query);

  InvitationDtos.AdminInvitationResponse getInvitationById(UUID invitationId);

  InvitationDtos.AdminInvitationResponse proposeInvitation(
      UUID proposerId,
      InvitationDtos.AdminProposeInvitationRequest request);

  void revokeInvitationById(UUID invitationId);
}
