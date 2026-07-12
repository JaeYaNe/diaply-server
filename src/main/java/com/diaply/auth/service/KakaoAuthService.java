package com.diaply.auth.service;

import com.diaply.auth.dto.TokenResponse;

public interface KakaoAuthService {
  TokenResponse kakaoLogin(String code, String redirectUri);

  TokenResponse kakaoLoginWithToken(String kakaoAccessToken);
}
