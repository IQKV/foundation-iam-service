package com.iqkv.foundation.iamservice.announcement;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("SiteAnnouncementTranslation Tests")
class SiteAnnouncementTranslationTest {

  @Test
  @DisplayName("Should get and set all fields")
  void shouldGetAndSetAllFields() {
    SiteAnnouncementTranslation translation = new SiteAnnouncementTranslation();
    UUID announcementId = UUID.randomUUID();
    String locale = "en-US";
    String title = "Welcome";
    String message = "Hello World";

    translation.setAnnouncementId(announcementId);
    translation.setLocale(locale);
    translation.setTitle(title);
    translation.setMessage(message);

    assertThat(translation.getAnnouncementId()).isEqualTo(announcementId);
    assertThat(translation.getLocale()).isEqualTo(locale);
    assertThat(translation.getTitle()).isEqualTo(title);
    assertThat(translation.getMessage()).isEqualTo(message);
  }
}
