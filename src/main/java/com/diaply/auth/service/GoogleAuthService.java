package com.diaply.auth.service;

import com.diaply.auth.dto.TokenResponse;

public interface GoogleAuthService {
  TokenResponse googleLogin(String code, String redirectUri);

  TokenResponse googleLoginWithIdToken(String idToken);
}
