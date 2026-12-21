package com.iqkv.foundation.iamservice.announcement.dto;

import java.util.List;

import com.iqkv.foundation.iamservice.announcement.SiteAnnouncement;
import com.iqkv.foundation.iamservice.announcement.SiteAnnouncementTranslation;

public final class SiteAnnouncementDtoMapper {

  private SiteAnnouncementDtoMapper() {
  }

  public static SiteAnnouncementDtos.SiteAnnouncementResponse toResponse(final SiteAnnouncement announcement) {
    final List<SiteAnnouncementDtos.SiteAnnouncementTranslationResponse> translationResponses = announcement.getTranslations()
        .stream()
        .map(t -> new SiteAnnouncementDtos.SiteAnnouncementTranslationResponse(
            t.getLocale(),
            t.getTitle(),
            t.getMessage()
        ))
        .toList();

    return new SiteAnnouncementDtos.SiteAnnouncementResponse(
        announcement.getId(),
        announcement.getType(),
        announcement.getStatus(),
        announcement.getCreatedAt(),
        translationResponses
    );
  }

  public static SiteAnnouncement toEntity(final SiteAnnouncementDtos.CreateSiteAnnouncementRequest request) {
    final SiteAnnouncement announcement = new SiteAnnouncement();
    announcement.setType(request.type());
    announcement.setStatus(request.status());
    announcement.setTranslations(request.translations().stream()
        .map(t -> {
          final SiteAnnouncementTranslation translation = new SiteAnnouncementTranslation();
          translation.setLocale(t.locale());
          translation.setTitle(t.title());
          translation.setMessage(t.message());
          return translation;
        })
        .toList());
    return announcement;
  }
}
