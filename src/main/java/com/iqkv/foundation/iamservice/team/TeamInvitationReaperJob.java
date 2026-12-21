package com.iqkv.foundation.iamservice.team;

import java.time.Instant;
import java.time.LocalDateTime;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TeamInvitationReaperJob {

  private static final Logger log = LoggerFactory.getLogger(TeamInvitationReaperJob.class);

  private final TeamInvitationMapper teamInvitationMapper;

  public TeamInvitationReaperJob(final TeamInvitationMapper teamInvitationMapper) {
    this.teamInvitationMapper = teamInvitationMapper;
  }

  @Scheduled(fixedDelayString = "${iqkv.invitation.reaper-interval:PT1H}")
  @SchedulerLock(name = "team-invitation-reaper", lockAtMostFor = "PT10M", lockAtLeastFor = "PT5M")
  @Transactional
  public void expireStaleInvitations() {
    final int expired = teamInvitationMapper.expireStale(Instant.now(), LocalDateTime.now());
    if (expired > 0) {
      log.info("Team invitation reaper: expired {} stale invitation(s)", expired);
    } else {
      log.debug("Team invitation reaper: no stale team invitations found");
    }
  }
}
