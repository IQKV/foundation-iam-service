package com.iqkv.foundation.iamservice.invitation;

import java.time.Instant;
import java.time.LocalDateTime;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Scheduled job that bulk-expires PENDING invitations whose TTL has passed.
 *
 * <p>Guarded by ShedLock so only one node runs the job in a clustered deployment.
 * Runs every hour; safe to run more frequently — the UPDATE is idempotent.
 */
@Component
public class InvitationReaperJob {

  private static final Logger log = LoggerFactory.getLogger(InvitationReaperJob.class);

  private final InvitationMapper invitationMapper;

  public InvitationReaperJob(final InvitationMapper invitationMapper) {
    this.invitationMapper = invitationMapper;
  }

  @Scheduled(fixedDelayString = "${iqkv.invitation.reaper-interval:PT1H}")
  @SchedulerLock(name = "invitation-reaper", lockAtMostFor = "PT10M", lockAtLeastFor = "PT5M")
  @Transactional
  public void expireStaleInvitations() {
    final int expired = invitationMapper.expireStale(Instant.now(), LocalDateTime.now());
    if (expired > 0) {
      log.info("Invitation reaper: expired {} stale invitation(s)", expired);
    } else {
      log.debug("Invitation reaper: no stale invitations found");
    }
  }
}
