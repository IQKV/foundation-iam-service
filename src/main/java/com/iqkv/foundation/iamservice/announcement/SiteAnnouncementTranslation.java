package com.iqkv.foundation.iamservice.announcement;

import java.util.UUID;

public class SiteAnnouncementTranslation {

  private UUID announcementId;
  private String locale;
  private String title;
  private String message;

  public UUID getAnnouncementId() {
    return announcementId;
  }

  public void setAnnouncementId(final UUID announcementId) {
    this.announcementId = announcementId;
  }

  public String getLocale() {
    return locale;
  }

  public void setLocale(final String locale) {
    this.locale = locale;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(final String title) {
    this.title = title;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(final String message) {
    this.message = message;
  }
}
