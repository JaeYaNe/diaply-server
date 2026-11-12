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
    return issueTokens(member);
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

    return issueTokens(member);
  }

  // 아래 삭제는 예외를 던져도 남아야 한다. 기본 롤백이면 재사용 감지가 아무것도 지우지 못한다.
  @Override
  @Transactional(noRollbackFor = CustomException.class)
  public TokenResponse refresh(String rawRefreshToken) {
    if (!jwtTokenProvider.validateRefreshToken(rawRefreshToken)) {
      throw new CustomException(ErrorCode.INVALID_TOKEN);
    }

    String userId = jwtTokenProvider.getUserIdFromToken(rawRefreshToken);
    RefreshToken stored = refreshTokenRepository.findById(hash(rawRefreshToken))
        .filter(rt -> rt.getUserId().equals(userId))
        .orElse(null);

    if (stored == null) {
      // 이미 회전됐거나 로그아웃된 토큰이 다시 왔다 → 탈취로 보고 이 회원의 모든 기기를 끊는다.
      refreshTokenRepository.deleteAllByUserId(userId);
      throw new CustomException(ErrorCode.INVALID_TOKEN);
    }

    refreshTokenRepository.delete(stored);
    if (stored.isExpired()) {
      throw new CustomException(ErrorCode.REFRESH_TOKEN_EXPIRED);
    }

    Member member = memberRepository.findById(userId)
        .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

    return issueTokens(member);
  }

  /** 토큰을 주면 그 기기만, 없으면(구버전 앱) 모든 기기를 로그아웃한다. */
  @Override
  @Transactional
  public void logout(String userId, String rawRefreshToken) {
    if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
      refreshTokenRepository.deleteAllByUserId(userId);
      return;
    }
    refreshTokenRepository.findById(hash(rawRefreshToken))
        .filter(rt -> rt.getUserId().equals(userId))
        .ifPresent(refreshTokenRepository::delete);
  }

  @Override
  @Transactional
  public TokenResponse issueTokens(Member member) {
    String accessToken  = jwtTokenProvider.generateAccessToken(member.getId(), member.getLoginId());
    String refreshToken = jwtTokenProvider.generateRefreshToken(member.getId(), member.getLoginId());

    refreshTokenRepository.deleteExpiredByUserId(member.getId(), LocalDateTime.now());
    refreshTokenRepository.save(RefreshToken.builder()
        .tokenHash(hash(refreshToken))
        .userId(member.getId())
        .expiresAt(LocalDateTime.now().plusSeconds(refreshExpirationMs / 1000))
        .build());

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
