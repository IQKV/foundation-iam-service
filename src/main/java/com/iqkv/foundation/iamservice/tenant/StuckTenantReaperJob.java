package com.iqkv.foundation.iamservice.tenant;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import com.iqkv.foundation.iamservice.infrastructure.config.TenancyConfigurationProperties;
import com.iqkv.foundation.iamservice.infrastructure.messaging.MessagingService;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class StuckTenantReaperJob {

  private static final Logger log = LoggerFactory.getLogger(StuckTenantReaperJob.class);

  private final TenantMapper tenantMapper;
  private final TenancyConfigurationProperties tenancyProps;
  private final MessagingService messagingService;

  public StuckTenantReaperJob(final TenantMapper tenantMapper,
                              final TenancyConfigurationProperties tenancyProps,
                              final MessagingService messagingService) {
    this.tenantMapper = tenantMapper;
    this.tenancyProps = tenancyProps;
    this.messagingService = messagingService;
  }

  @Scheduled(cron = "0 */5 * * * *")
  @SchedulerLock(name = "StuckTenantReaperJob.reapStuckTenants",
                 lockAtMostFor = "PT4M", lockAtLeastFor = "PT1M")
  public void reapStuckTenants() {
    final Instant cutoff = Instant.now().minus(tenancyProps.provisioningTimeout());
    final List<Tenant> stuckTenants = tenantMapper.findStuckProvisioning(cutoff);

    if (stuckTenants.isEmpty()) {
      return;
    }

    for (final Tenant tenant : stuckTenants) {
      tenantMapper.updateStatus(tenant.getTenantKey(), TenantStatus.PROVISIONING_FAILED.name(), LocalDateTime.now());
      messagingService.publishTenantProvisioningFailed(tenant.getTenantKey());
      log.error("Marked stuck tenant as PROVISIONING_FAILED: tenantKey={}, createdAt={}",
          tenant.getTenantKey(), tenant.getCreatedAt());
    }

    log.warn("Reaped {} stuck tenant(s) that exceeded provisioning timeout of {}",
        stuckTenants.size(), tenancyProps.provisioningTimeout());
  }
}
