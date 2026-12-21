package com.iqkv.foundation.iamservice.announcement.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.iqkv.foundation.iamservice.announcement.SiteAnnouncementStatus;

public final class SiteAnnouncementDtos {

  private SiteAnnouncementDtos() {
  }

  public record SiteAnnouncementTranslationRequest(
      String locale,
      String title,
      String message) {
  }

  public record CreateSiteAnnouncementRequest(
      String type,
      SiteAnnouncementStatus status,
      List<SiteAnnouncementTranslationRequest> translations) {
  }

  public record UpdateSiteAnnouncementRequest(
      String type,
      SiteAnnouncementStatus status,
      List<SiteAnnouncementTranslationRequest> translations) {
  }

  public record SiteAnnouncementTranslationResponse(
      String locale,
      String title,
      String message) {
  }

  public record SiteAnnouncementResponse(
      UUID id,
      String type,
      SiteAnnouncementStatus status,
      LocalDateTime createdAt,
      List<SiteAnnouncementTranslationResponse> translations) {
  }

  public record SiteAnnouncementListResponse(
      List<SiteAnnouncementResponse> items,
      long totalElements) {
  }
}
