/*
 * Copyright 2026 iQKV Foundation Team.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.iqkv.foundation.iamservice.usage;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import com.iqkv.foundation.iamservice.infrastructure.messaging.MessagingService;
import com.iqkv.foundation.usage.spi.MetricKeys;
import com.iqkv.foundation.usage.spi.MetricUnit;
import com.iqkv.foundation.usage.spi.SubjectType;
import com.iqkv.foundation.usage.spi.UsageEventKind;
import com.iqkv.foundation.usage.spi.UsageReportedEvent;
import com.iqkv.foundation.usage.spi.UsageReporter;
import org.springframework.stereotype.Service;

/**
 * IAM's producer-side adapter for the platform metering layer.
 *
 * <p>Implements the neutral {@link UsageReporter} contract by publishing each statement to the shared
 * {@code iqkv.events} exchange under the {@code usage.reported} routing key, where billing's usage
 * ledger consumes it. Reporting is best-effort and idempotent on {@code eventId}, so a duplicate or
 * redelivered statement is collapsed by the ledger.
 */
@Service
public class IamUsageReporter implements UsageReporter {

  private static final String SOURCE = "foundation-iam-service";

  private final MessagingService messagingService;

  public IamUsageReporter(final MessagingService messagingService) {
    this.messagingService = messagingService;
  }

  @Override
  public void report(final UsageReportedEvent event) {
    messagingService.publishUsageReported(event);
  }

  /**
   * Reports a change in a tenant's member count; positive when a member is added, negative when one
   * is removed. Each statement carries a fresh idempotency key, so the ledger applies it once.
   *
   * @param tenantKey the tenant whose membership changed
   * @param delta     the signed change in member count
   */
  public void reportMemberCountDelta(final String tenantKey, final long delta) {
    report(new UsageReportedEvent(
        UUID.randomUUID().toString(),
        SubjectType.TENANT,
        tenantKey,
        MetricKeys.PLATFORM_MEMBERS,
        UsageEventKind.DELTA,
        delta,
        MetricUnit.COUNT,
        Instant.now(),
        SOURCE,
        Map.of()));
  }
}
