package com.iqkv.foundation.iamservice.passwordreset;

import java.time.Instant;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpiredPasswordResetTokenReaperJob {

  private static final Logger log = LoggerFactory.getLogger(ExpiredPasswordResetTokenReaperJob.class);

  private final PasswordResetTokenMapper passwordResetTokenMapper;

  public ExpiredPasswordResetTokenReaperJob(final PasswordResetTokenMapper passwordResetTokenMapper) {
    this.passwordResetTokenMapper = passwordResetTokenMapper;
  }

  @Scheduled(cron = "0 0 * * * *")
  @SchedulerLock(name = "ExpiredPasswordResetTokenReaperJob.cleanup",
                 lockAtMostFor = "PT55M", lockAtLeastFor = "PT5M")
  public void cleanup() {
    log.debug("Cleaning up expired password reset tokens");
    passwordResetTokenMapper.deleteByExpiresAtBefore(Instant.now());
  }
}
