package com.iqkv.foundation.iamservice.announcement;

import java.util.List;
import java.util.UUID;

import com.iqkv.foundation.iamservice.announcement.dto.SiteAnnouncementDtos;

public interface SiteAnnouncementService {

  SiteAnnouncementDtos.SiteAnnouncementResponse create(SiteAnnouncementDtos.CreateSiteAnnouncementRequest request);

  SiteAnnouncementDtos.SiteAnnouncementResponse update(UUID id, SiteAnnouncementDtos.UpdateSiteAnnouncementRequest request);

  void delete(UUID id);

  SiteAnnouncementDtos.SiteAnnouncementResponse getById(UUID id);

  void publish(UUID id);

  SiteAnnouncementDtos.SiteAnnouncementListResponse getAll(int limit, int offset);

  List<SiteAnnouncementDtos.SiteAnnouncementResponse> getActiveByLocale(String locale);

}
