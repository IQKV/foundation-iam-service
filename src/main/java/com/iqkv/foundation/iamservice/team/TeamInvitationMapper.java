package com.iqkv.foundation.iamservice.team;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TeamInvitationMapper {

  int insertIfNotExists(TeamInvitation invitation);

  Optional<TeamInvitation> findByToken(String token);

  Optional<TeamInvitation> findById(UUID id);

  List<TeamInvitation> findPendingByTeamId(@Param("teamId") UUID teamId);

  boolean existsPendingForTeamAndEmail(
      @Param("teamId") UUID teamId,
      @Param("invitedEmail") String invitedEmail);

  void updateStatus(
      @Param("id") UUID id,
      @Param("status") String status,
      @Param("updatedAt") LocalDateTime updatedAt);

  void markAccepted(
      @Param("id") UUID id,
      @Param("acceptedAt") Instant acceptedAt,
      @Param("updatedAt") LocalDateTime updatedAt);

  int expireStale(
      @Param("now") Instant now,
      @Param("updatedAt") LocalDateTime updatedAt);
}
