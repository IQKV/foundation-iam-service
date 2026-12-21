package com.iqkv.foundation.iamservice.platformauthority;

import java.util.List;
import java.util.UUID;

/**
 * Service for managing platform-level user authorities.
 */
public interface PlatformAuthorityService {

  /**
   * Replaces all platform authorities for a given user.
   *
   * @param userId      the user ID
   * @param authorities the list of authorities to grant
   * @param updatedBy   the actor performing the update
   */
  void updateUserAuthorities(UUID userId, List<String> authorities, String updatedBy);

  /**
   * Retrieves all platform authorities assigned to a given user.
   *
   * @param userId the user ID
   * @return list of authorities
   */
  List<String> getUserAuthorities(UUID userId);
}
