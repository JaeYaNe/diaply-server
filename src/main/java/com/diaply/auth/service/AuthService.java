package com.diaply.auth.service;

import com.diaply.auth.dto.LoginRequest;
import com.diaply.auth.dto.SignupRequest;
import com.diaply.auth.dto.TokenResponse;
import com.diaply.member.entity.Member;

public interface AuthService {

  TokenResponse signup(SignupRequest request);
  TokenResponse login(LoginRequest request);
  TokenResponse refresh(String refreshToken);
  void logout(String userId, String refreshToken);
  /** 카카오·구글 로그인도 이 발급을 쓴다. */
  TokenResponse issueTokens(Member member);
  boolean existsByLoginId(String loginId);
}
