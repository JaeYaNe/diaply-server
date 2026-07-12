package com.diaply.auth.service;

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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class KakaoAuthServiceImpl implements KakaoAuthService {

  private final MemberRepository memberRepository;
  private final JwtTokenProvider jwtTokenProvider;
  private final RefreshTokenRepository refreshTokenRepository;
  private final RestTemplate restTemplate;

  @Value("${kakao.client-id}")
  private String clientId;

  @Value("${kakao.client-secret:}")
  private String clientSecret;

  @Value("${kakao.app-id:}")
  private String appId;

  @Value("${jwt.refresh-expiration-ms}")
  private long refreshExpirationMs;

  @Override
  public TokenResponse kakaoLogin(String code, String redirectUri) {
    String kakaoAccessToken = fetchKakaoToken(code, redirectUri);
    return kakaoLoginWithToken(kakaoAccessToken);
  }

  @Override
  public TokenResponse kakaoLoginWithToken(String kakaoAccessToken) {
    validateTokenAppId(kakaoAccessToken);

    Map<String, Object> userInfo = fetchKakaoUserInfo(kakaoAccessToken);

    String kakaoId = String.valueOf(userInfo.get("id"));
    String loginId = "kakao_" + kakaoId;

    @SuppressWarnings("unchecked")
    Map<String, Object> properties = (Map<String, Object>) userInfo.getOrDefault("properties", Map.of());
    String nickNm = (String) properties.getOrDefault("nickname", "카카오유저");

    @SuppressWarnings("unchecked")
    Map<String, Object> kakaoAccount = (Map<String, Object>) userInfo.getOrDefault("kakao_account", Map.of());
    @SuppressWarnings("unchecked")
    Map<String, Object> profile = (Map<String, Object>) kakaoAccount.getOrDefault("profile", Map.of());
    String profileImageUrl = (String) profile.getOrDefault("profile_image_url", null);
    String email = (String) kakaoAccount.getOrDefault("email", null);

    Member member = memberRepository.findByLoginIdAndDelYn(loginId, "N")
        .orElseGet(() -> createKakaoMember(loginId, nickNm, profileImageUrl, email));

    // 재로그인 시 이메일·프로필 이미지 최신 동기화
    member.updateSocialProfile(email, profileImageUrl);

    return buildTokenResponse(member);
  }

  private Member createKakaoMember(String loginId, String nickNm, String profileImageUrl, String email) {
    String finalNickNm = nickNm;
    int suffix = 1;
    while (memberRepository.existsByNickNm(finalNickNm)) {
      finalNickNm = nickNm + suffix++;
    }

    Member member = Member.builder()
        .id(IdGenerator.generate())
        .loginId(loginId)
        .pw("")
        .nickNm(finalNickNm)
        .serviceType("K")
        .socialProfileUrl(profileImageUrl)
        .email(email)
        .build();

    return memberRepository.save(member);
  }

  @SuppressWarnings("unchecked")
  private String fetchKakaoToken(String code, String redirectUri) {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

    MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
    body.add("grant_type", "authorization_code");
    body.add("client_id", clientId);
    body.add("redirect_uri", redirectUri);
    body.add("code", code);
    if (!clientSecret.isBlank()) body.add("client_secret", clientSecret);

    log.debug("카카오 토큰 요청: clientId={}, redirectUri={}", clientId, redirectUri);
    try {
      ResponseEntity<Map> response = restTemplate.postForEntity(
          "https://kauth.kakao.com/oauth/token",
          new HttpEntity<>(body, headers),
          Map.class
      );
      String accessToken = (String) response.getBody().get("access_token");
      if (accessToken == null) {
        log.error("카카오 토큰 응답에 access_token 없음: {}", response.getBody());
        throw new RuntimeException("카카오 토큰 발급 실패");
      }
      return accessToken;
    } catch (HttpClientErrorException e) {
      log.error("카카오 토큰 교환 실패 [{}] body=[{}] headers=[{}]",
          e.getStatusCode(),
          e.getResponseBodyAsString(java.nio.charset.StandardCharsets.UTF_8),
          e.getResponseHeaders());
      throw new RuntimeException("카카오 인증 실패");
    } catch (Exception e) {
      log.error("카카오 토큰 요청 예외: {}", e.getMessage(), e);
      throw new RuntimeException("카카오 인증 실패");
    }
  }

  // 토큰 발급 앱 검증(구글 aud 검증과 대칭). kakao.app-id 미설정 시 기존 배포 호환을 위해 스킵.
  @SuppressWarnings("unchecked")
  private void validateTokenAppId(String kakaoAccessToken) {
    if (appId.isBlank()) {
      return;
    }

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(kakaoAccessToken);

    Map<String, Object> tokenInfo;
    try {
      ResponseEntity<Map> response = restTemplate.exchange(
          "https://kapi.kakao.com/v1/user/access_token_info",
          HttpMethod.GET,
          new HttpEntity<>(headers),
          Map.class
      );
      tokenInfo = response.getBody();
    } catch (HttpClientErrorException e) {
      log.warn("카카오 토큰 정보 조회 실패 [{}]", e.getStatusCode());
      throw new CustomException(ErrorCode.INVALID_TOKEN);
    }

    String tokenAppId = tokenInfo == null ? null : String.valueOf(tokenInfo.get("app_id"));
    if (!appId.equals(tokenAppId)) {
      log.warn("카카오 토큰 app_id 불일치: {}", tokenAppId);
      throw new CustomException(ErrorCode.INVALID_TOKEN);
    }
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> fetchKakaoUserInfo(String kakaoAccessToken) {
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(kakaoAccessToken);

    try {
      ResponseEntity<Map> response = restTemplate.exchange(
          "https://kapi.kakao.com/v2/user/me",
          HttpMethod.GET,
          new HttpEntity<>(headers),
          Map.class
      );
      return response.getBody();
    } catch (HttpClientErrorException e) {
      log.warn("카카오 사용자 정보 조회 실패 [{}]", e.getStatusCode());
      throw new CustomException(ErrorCode.INVALID_TOKEN);
    }
  }

  private TokenResponse buildTokenResponse(Member member) {
    String accessToken  = jwtTokenProvider.generateAccessToken(member.getId(), member.getLoginId());
    String refreshToken = jwtTokenProvider.generateRefreshToken(member.getId(), member.getLoginId());
    LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(refreshExpirationMs / 1000);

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
}
