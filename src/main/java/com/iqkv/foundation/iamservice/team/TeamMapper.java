package com.iqkv.foundation.iamservice.team;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TeamMapper {

  void insert(Team team);

  Optional<Team> findById(UUID id);

  List<Team> findByMemberUserId(@Param("userId") UUID userId);

  void update(Team team);
}
