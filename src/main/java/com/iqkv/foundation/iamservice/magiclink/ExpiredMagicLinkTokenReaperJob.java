package com.iqkv.foundation.iamservice.magiclink;

import java.time.Instant;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpiredMagicLinkTokenReaperJob {

  private static final Logger log = LoggerFactory.getLogger(ExpiredMagicLinkTokenReaperJob.class);

  private final MagicLinkTokenMapper magicLinkTokenMapper;

  public ExpiredMagicLinkTokenReaperJob(final MagicLinkTokenMapper magicLinkTokenMapper) {
    this.magicLinkTokenMapper = magicLinkTokenMapper;
  }

  @Scheduled(cron = "0 0 * * * *")
  @SchedulerLock(name = "ExpiredMagicLinkTokenReaperJob.cleanup",
                 lockAtMostFor = "PT55M", lockAtLeastFor = "PT5M")
  public void cleanup() {
    log.debug("Cleaning up expired magic link tokens");
    magicLinkTokenMapper.deleteByExpiresAtBefore(Instant.now());
  }
}

