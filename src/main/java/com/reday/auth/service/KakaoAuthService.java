package com.reday.auth.service;

import com.reday.auth.dto.TokenResponse;

public interface KakaoAuthService {
  TokenResponse kakaoLogin(String code, String redirectUri);
}
