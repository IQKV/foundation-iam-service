package com.iqkv.foundation.iamservice.platformnote;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PlatformNoteMapper {

  void insert(PlatformNote note);

  void update(PlatformNote note);

  void delete(@Param("id") UUID id);

  Optional<PlatformNote> findById(@Param("id") UUID id);

  List<PlatformNote> findAll(@Param("search") String search,
                             @Param("severity") String severity,
                             @Param("status") String status,
                             @Param("sortBy") String sortBy,
                             @Param("sortDir") String sortDir,
                             @Param("limit") int limit,
                             @Param("offset") int offset);

  long countAll(@Param("search") String search,
                @Param("severity") String severity,
                @Param("status") String status);
}
