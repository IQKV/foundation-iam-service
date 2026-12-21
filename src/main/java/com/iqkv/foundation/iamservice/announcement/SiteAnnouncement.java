package com.iqkv.foundation.iamservice.announcement;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SiteAnnouncement {

  private UUID id;
  private String type;
  private SiteAnnouncementStatus status;
  private LocalDateTime createdAt;
  private List<SiteAnnouncementTranslation> translations = new ArrayList<>();

  public UUID getId() {
    return id;
  }

  public void setId(final UUID id) {
    this.id = id;
  }

  public String getType() {
    return type;
  }

  public void setType(final String type) {
    this.type = type;
  }

  public SiteAnnouncementStatus getStatus() {
    return status;
  }

  public void setStatus(final SiteAnnouncementStatus status) {
    this.status = status;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(final LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public List<SiteAnnouncementTranslation> getTranslations() {
    return translations;
  }

  public void setTranslations(final List<SiteAnnouncementTranslation> translations) {
    this.translations = translations;
  }
}
