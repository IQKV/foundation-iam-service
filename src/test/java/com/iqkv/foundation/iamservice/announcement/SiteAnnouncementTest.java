package com.iqkv.foundation.iamservice.announcement;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("SiteAnnouncement Tests")
class SiteAnnouncementTest {

  @Test
  @DisplayName("Should get and set all fields")
  void shouldGetAndSetAllFields() {
    SiteAnnouncement announcement = new SiteAnnouncement();
    UUID id = UUID.randomUUID();
    String type = "INFO";
    SiteAnnouncementStatus status = SiteAnnouncementStatus.PUBLISHED;
    LocalDateTime createdAt = LocalDateTime.now();
    List<SiteAnnouncementTranslation> translations = new ArrayList<>();

    announcement.setId(id);
    announcement.setType(type);
    announcement.setStatus(status);
    announcement.setCreatedAt(createdAt);
    announcement.setTranslations(translations);

    assertThat(announcement.getId()).isEqualTo(id);
    assertThat(announcement.getType()).isEqualTo(type);
    assertThat(announcement.getStatus()).isEqualTo(status);
    assertThat(announcement.getCreatedAt()).isEqualTo(createdAt);
    assertThat(announcement.getTranslations()).isEqualTo(translations);
  }
}
