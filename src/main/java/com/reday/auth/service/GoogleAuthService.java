package com.reday.auth.service;

import com.reday.auth.dto.TokenResponse;

public interface GoogleAuthService {
  TokenResponse googleLogin(String code, String redirectUri);
}
