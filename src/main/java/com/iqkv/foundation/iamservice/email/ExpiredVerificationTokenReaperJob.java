package com.iqkv.foundation.iamservice.email;

import java.time.Instant;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpiredVerificationTokenReaperJob {

  private static final Logger log = LoggerFactory.getLogger(ExpiredVerificationTokenReaperJob.class);

  private final EmailVerificationTokenMapper emailVerificationTokenMapper;

  public ExpiredVerificationTokenReaperJob(final EmailVerificationTokenMapper emailVerificationTokenMapper) {
    this.emailVerificationTokenMapper = emailVerificationTokenMapper;
  }

  @Scheduled(cron = "0 0 * * * *")
  @SchedulerLock(name = "ExpiredVerificationTokenReaperJob.cleanup",
                 lockAtMostFor = "PT55M", lockAtLeastFor = "PT5M")
  public void cleanup() {
    log.debug("Cleaning up expired email verification tokens");
    emailVerificationTokenMapper.deleteByExpiresAtBefore(Instant.now());
  }
}
