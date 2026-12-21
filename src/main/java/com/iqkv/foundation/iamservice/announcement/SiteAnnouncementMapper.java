package com.iqkv.foundation.iamservice.announcement;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SiteAnnouncementMapper {

  void insert(SiteAnnouncement announcement);

  void insertTranslation(SiteAnnouncementTranslation translation);

  void update(SiteAnnouncement announcement);

  void deleteTranslations(@Param("announcementId") UUID announcementId);

  void delete(@Param("id") UUID id);

  Optional<SiteAnnouncement> findById(@Param("id") UUID id);

  List<SiteAnnouncement> findAll(@Param("limit") int limit, @Param("offset") int offset);

  long countAll();

  List<SiteAnnouncement> findActiveByLocale(@Param("locale") String locale);

}
