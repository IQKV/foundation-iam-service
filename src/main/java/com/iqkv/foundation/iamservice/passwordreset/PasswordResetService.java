package com.iqkv.foundation.iamservice.passwordreset;

public interface PasswordResetService {

  void initiate(String email);

  void complete(String token, String newPassword);
}
