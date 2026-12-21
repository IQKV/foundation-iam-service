package com.iqkv.foundation.iamservice.magiclink;

import com.iqkv.foundation.iamservice.authentication.dto.AuthenticationDtos.TokenResponse;

public interface MagicLinkService {

  void initiate(String email, String tenantKey);

  void resend(String email, String tenantKey);

  TokenResponse exchange(String token);
}

