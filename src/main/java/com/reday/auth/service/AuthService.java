package com.reday.auth.service;

import com.reday.auth.dto.LoginRequest;
import com.reday.auth.dto.SignupRequest;
import com.reday.auth.dto.TokenResponse;

public interface AuthService {

  TokenResponse signup(SignupRequest request);
  TokenResponse login(LoginRequest request);
  TokenResponse refresh(String refreshToken);
  void logout(String userId);
  boolean existsByLoginId(String loginId);
}
