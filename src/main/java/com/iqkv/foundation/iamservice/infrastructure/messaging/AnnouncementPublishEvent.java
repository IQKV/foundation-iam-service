package com.iqkv.foundation.iamservice.infrastructure.messaging;

import java.time.Instant;
import java.util.UUID;

public record AnnouncementPublishEvent(
    UUID announcementId,
    Instant occurredAt) {
}
