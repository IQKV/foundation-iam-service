package com.iqkv.foundation.iamservice.denylist;

import java.time.Instant;
import java.util.UUID;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TokenDenylistService {

  private static final Logger log = LoggerFactory.getLogger(TokenDenylistService.class);

  private final TokenDenylistMapper mapper;

  public TokenDenylistService(final TokenDenylistMapper mapper) {
    this.mapper = mapper;
  }

  public void denyToken(final String jti, final UUID userId, final Instant expiresAt) {
    var entry = new TokenDenylist();
    entry.setId(UUID.randomUUID());
    entry.setJti(jti);
    entry.setUserId(userId);
    entry.setExpiresAt(expiresAt);
    entry.setCreatedAt(Instant.now());
    mapper.insert(entry);
  }

  public boolean isRevoked(final String jti) {
    return mapper.existsByJti(jti);
  }

  @Scheduled(cron = "0 0 * * * *")
  @SchedulerLock(name = "TokenDenylistService.cleanupExpired",
                 lockAtMostFor = "PT55M", lockAtLeastFor = "PT5M")
  public void cleanupExpired() {
    log.debug("Cleaning up expired token denylist entries");
    mapper.deleteByExpiresAtBefore(Instant.now());
  }
}
