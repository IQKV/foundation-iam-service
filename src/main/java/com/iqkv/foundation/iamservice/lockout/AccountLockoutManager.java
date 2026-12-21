package com.iqkv.foundation.iamservice.lockout;

import java.time.Instant;
import java.util.UUID;

import com.iqkv.foundation.iamservice.infrastructure.config.AuthConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
public class AccountLockoutManager {

  private final FailedLoginAttemptMapper mapper;
  private final int threshold;
  private final java.time.Duration lockoutDuration;

  public AccountLockoutManager(
      final FailedLoginAttemptMapper mapper,
      final AuthConfigurationProperties authProps) {
    this.mapper = mapper;
    this.threshold = authProps.security().rateLimiting().loginAttempts();
    this.lockoutDuration = authProps.security().rateLimiting().lockoutDuration();
  }

  public void recordFailedAttempt(final String email) {
    var attempt = new FailedLoginAttempt();
    attempt.setId(UUID.randomUUID());
    attempt.setEmail(email);
    attempt.setAttemptedAt(Instant.now());
    mapper.insert(attempt);
  }

  public boolean isLocked(final String email) {
    var since = Instant.now().minus(lockoutDuration);
    var count = mapper.countByEmailAndAttemptedAtAfter(email, since);
    return count >= threshold;
  }

  public void reset(final String email) {
    mapper.deleteByEmail(email);
  }
}
