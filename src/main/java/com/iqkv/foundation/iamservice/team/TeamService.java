package com.iqkv.foundation.iamservice.team;

import java.util.List;
import java.util.UUID;

public interface TeamService {

  TeamDtos.TeamResponse createTeam(UUID callerId, TeamDtos.CreateTeamRequest request);

  List<TeamDtos.TeamResponse> listMyTeams(UUID callerId);

  TeamDtos.TeamWithMembersResponse getTeam(UUID teamId, UUID callerId);

  TeamDtos.TeamResponse updateTeam(UUID teamId, UUID callerId, TeamDtos.UpdateTeamRequest request);

  List<TeamDtos.TeamMemberResponse> listMembers(UUID teamId, UUID callerId);

  TeamDtos.TeamInvitationResponse sendInvitation(UUID teamId, UUID callerId, TeamDtos.SendTeamInvitationRequest request);

  List<TeamDtos.TeamInvitationResponse> listInvitations(UUID teamId, UUID callerId);

  TeamDtos.TeamInvitationPreviewResponse previewInvitation(String token);

  TeamDtos.AcceptTeamInvitationResponse acceptInvitation(String token, UUID callerId);

  void revokeInvitation(UUID teamId, UUID invitationId, UUID callerId);

  void removeMember(UUID teamId, UUID targetUserId, UUID callerId);

  void updateMemberRole(UUID teamId, UUID targetUserId, UUID callerId, TeamDtos.UpdateMemberRoleRequest request);
}
