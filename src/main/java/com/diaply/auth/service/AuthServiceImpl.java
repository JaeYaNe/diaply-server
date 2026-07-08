package com.diaply.auth.service;

import com.diaply.auth.dto.LoginRequest;
import com.diaply.auth.dto.SignupRequest;
import com.diaply.auth.dto.TokenResponse;
import com.diaply.auth.entity.RefreshToken;
import com.diaply.auth.jwt.JwtTokenProvider;
import com.diaply.auth.repository.RefreshTokenRepository;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.common.util.IdGenerator;
import com.diaply.member.entity.Member;
import com.diaply.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

  private final MemberRepository memberRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtTokenProvider jwtTokenProvider;
  private final RefreshTokenRepository refreshTokenRepository;

  @Value("${jwt.refresh-expiration-ms}")
  private long refreshExpirationMs;

  @Override
  @Transactional
  public TokenResponse signup(SignupRequest request) {
    if (memberRepository.existsByLoginIdAndDelYn(request.getLoginId(), "N")) {
      throw new CustomException(ErrorCode.EMAIL_DUPLICATE);
    }
    if (memberRepository.existsByNickNm(request.getNickname())) {
      throw new CustomException(ErrorCode.NICKNAME_DUPLICATE);
    }

    Member member = Member.builder()
        .id(IdGenerator.generate())
        .loginId(request.getLoginId())
        .pw(passwordEncoder.encode(request.getPassword()))
        .nickNm(request.getNickname())
        .build();

    memberRepository.save(member);
    return buildTokenResponse(member);
  }

  // 계정 미존재 시에도 비밀번호 대조와 동일한 연산을 수행해 응답 시간 차이를 줄인다(열거 공격 방지).
  private static final String DUMMY_HASH =
      "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

  @Override
  @Transactional
  public TokenResponse login(LoginRequest request) {
    Member member = memberRepository.findByLoginIdAndDelYn(request.getLoginId(), "N")
        .orElse(null);

    if (member == null) {
      passwordEncoder.matches(request.getPassword(), DUMMY_HASH);
      throw new CustomException(ErrorCode.INVALID_CREDENTIALS);
    }

    if (!passwordEncoder.matches(request.getPassword(), member.getPw())) {
      throw new CustomException(ErrorCode.INVALID_CREDENTIALS);
    }

    return buildTokenResponse(member);
  }

  @Override
  @Transactional
  public TokenResponse refresh(String rawRefreshToken) {
    if (!jwtTokenProvider.validateToken(rawRefreshToken)) {
      throw new CustomException(ErrorCode.INVALID_TOKEN);
    }

    String userId = jwtTokenProvider.getUserIdFromToken(rawRefreshToken);
    RefreshToken stored = refreshTokenRepository.findById(userId)
        .orElseThrow(() -> new CustomException(ErrorCode.REFRESH_TOKEN_NOT_FOUND));

    if (stored.isExpired()) {
      refreshTokenRepository.delete(stored);
      throw new CustomException(ErrorCode.REFRESH_TOKEN_EXPIRED);
    }

    if (!stored.getTokenHash().equals(hash(rawRefreshToken))) {
      // 토큰 재사용 공격 감지 → 저장된 토큰 무효화
      refreshTokenRepository.delete(stored);
      throw new CustomException(ErrorCode.INVALID_TOKEN);
    }

    Member member = memberRepository.findById(userId)
        .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

    return buildTokenResponse(member);
  }

  @Override
  @Transactional
  public void logout(String userId) {
    refreshTokenRepository.deleteById(userId);
  }

  private TokenResponse buildTokenResponse(Member member) {
    String accessToken  = jwtTokenProvider.generateAccessToken(member.getId(), member.getLoginId());
    String refreshToken = jwtTokenProvider.generateRefreshToken(member.getId(), member.getLoginId());

    LocalDateTime expiresAt = LocalDateTime.now()
        .plusSeconds(refreshExpirationMs / 1000);

    RefreshToken entity = refreshTokenRepository.findById(member.getId())
        .map(rt -> { rt.rotate(hash(refreshToken), expiresAt); return rt; })
        .orElseGet(() -> RefreshToken.builder()
            .userId(member.getId())
            .tokenHash(hash(refreshToken))
            .expiresAt(expiresAt)
            .build());

    refreshTokenRepository.save(entity);

    return TokenResponse.builder()
        .accessToken(accessToken)
        .refreshToken(refreshToken)
        .userId(member.getId())
        .nickNm(member.getNickNm())
        .build();
  }

  private String hash(String token) {
    try {
      MessageDigest md = MessageDigest.getInstance("SHA-256");
      byte[] bytes = md.digest(token.getBytes(StandardCharsets.UTF_8));
      StringBuilder sb = new StringBuilder();
      for (byte b : bytes) sb.append(String.format("%02x", b));
      return sb.toString();
    } catch (NoSuchAlgorithmException e) {
      throw new RuntimeException("SHA-256 unavailable", e);
    }
  }

  @Override
  public boolean existsByLoginId(String loginId) {
    return memberRepository.existsByLoginIdAndDelYn(loginId, "N");
  }
}
