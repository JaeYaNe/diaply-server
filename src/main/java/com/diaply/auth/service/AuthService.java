package com.diaply.auth.service;

import com.diaply.auth.dto.LoginRequest;
import com.diaply.auth.dto.SignupRequest;
import com.diaply.auth.dto.TokenResponse;

public interface AuthService {

  TokenResponse signup(SignupRequest request);
  TokenResponse login(LoginRequest request);
  TokenResponse refresh(String refreshToken);
  void logout(String userId);
  boolean existsByLoginId(String loginId);
}
