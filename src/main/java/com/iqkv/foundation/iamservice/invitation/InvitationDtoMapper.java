package com.iqkv.foundation.iamservice.invitation;

import java.time.ZoneOffset;

/**
 * Static mapper between {@link TenantInvitation} domain objects and {@link InvitationDtos} records.
 * Final utility class — no instances, no Spring bean.
 */
public final class InvitationDtoMapper {

  private InvitationDtoMapper() {
  }

  public static InvitationDtos.InvitationResponse toResponse(final TenantInvitation invitation) {
    if (invitation == null) {
      throw new IllegalArgumentException("invitation must not be null");
    }
    return new InvitationDtos.InvitationResponse(
        invitation.getId(),
        invitation.getTenantKey(),
        invitation.getInvitedEmail(),
        invitation.getAuthority(),
        invitation.getStatus().name(),
        invitation.getExpiresAt(),
        invitation.getCreatedAt().toInstant(ZoneOffset.UTC));
  }

  public static InvitationDtos.AdminInvitationResponse toAdminResponse(final TenantInvitation invitation) {
    if (invitation == null) {
      throw new IllegalArgumentException("invitation must not be null");
    }
    return new InvitationDtos.AdminInvitationResponse(
        invitation.getId(),
        invitation.getTenantKey(),
        invitation.getInvitedEmail(),
        invitation.getAuthority(),
        invitation.getStatus().name(),
        invitation.getInvitedBy(),
        invitation.getExpiresAt(),
        invitation.getAcceptedAt(),
        invitation.getCreatedAt().toInstant(ZoneOffset.UTC),
        invitation.getUpdatedAt().toInstant(ZoneOffset.UTC));
  }

  public static InvitationDtos.InvitationPreviewResponse toPreviewResponse(
      final TenantInvitation invitation,
      final String tenantName,
      final boolean requiresSignup) {
    if (invitation == null) {
      throw new IllegalArgumentException("invitation must not be null");
    }
    return new InvitationDtos.InvitationPreviewResponse(
        invitation.getId(),
        tenantName,
        invitation.getInvitedEmail(),
        invitation.getAuthority(),
        invitation.getExpiresAt(),
        requiresSignup);
  }
}
