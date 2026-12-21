package com.iqkv.foundation.iamservice.platformauthority;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.iqkv.foundation.iamservice.user.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlatformAuthorityServiceImpl implements PlatformAuthorityService {

  private final PlatformAuthorityMapper platformAuthorityMapper;
  private final UserService userService;

  public PlatformAuthorityServiceImpl(final PlatformAuthorityMapper platformAuthorityMapper, final UserService userService) {
    this.platformAuthorityMapper = platformAuthorityMapper;
    this.userService = userService;
  }

  @Override
  @Transactional
  public void updateUserAuthorities(UUID userId, List<String> authorities, String updatedBy) {
    // Verify user exists; throws UserNotFoundException if not
    userService.getUserById(userId);

    // Get current authorities
    List<String> currentAuthorities = platformAuthorityMapper.findAuthorityValuesByUserId(userId);

    // Determine authorities to remove
    for (final String currentAuth : currentAuthorities) {
      if (!authorities.contains(currentAuth)) {
        platformAuthorityMapper.deleteByUserIdAndRole(userId, currentAuth);
      }
    }

    // Determine authorities to add
    for (final String newAuth : authorities) {
      if (!currentAuthorities.contains(newAuth)) {
        PlatformAuthority authority = new PlatformAuthority();
        authority.setId(UUID.randomUUID());
        authority.setUserId(userId);
        authority.setRole(newAuth); // using setRole since the mapper and entity expect that
        authority.setGrantedAt(Instant.now());
        authority.setGrantedBy(updatedBy);
        platformAuthorityMapper.insert(authority);
      }
    }
  }

  @Override
  @Transactional(readOnly = true)
  public List<String> getUserAuthorities(UUID userId) {
    // Verify user exists; throws UserNotFoundException if not
    userService.getUserById(userId);
    return platformAuthorityMapper.findAuthorityValuesByUserId(userId);
  }
}
