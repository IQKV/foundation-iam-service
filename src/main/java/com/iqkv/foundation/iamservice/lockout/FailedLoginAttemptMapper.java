package com.iqkv.foundation.iamservice.lockout;

import java.time.Instant;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FailedLoginAttemptMapper {

  void insert(FailedLoginAttempt attempt);

  long countByEmailAndAttemptedAtAfter(
      @Param("email") String email,
      @Param("since") Instant since);

  void deleteByEmail(String email);
}
