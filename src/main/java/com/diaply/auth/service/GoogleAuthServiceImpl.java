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
public class GoogleAuthServiceImpl implements GoogleAuthService {

  private final MemberRepository memberRepository;
  private final JwtTokenProvider jwtTokenProvider;
  private final RefreshTokenRepository refreshTokenRepository;
  private final RestTemplate restTemplate;

  @Value("${google.client-id}")
  private String clientId;

  @Value("${google.client-secret}")
  private String clientSecret;

  @Value("${google.android-client-id:}")
  private String androidClientId;

  @Value("${jwt.refresh-expiration-ms}")
  private long refreshExpirationMs;

  @Override
  public TokenResponse googleLogin(String code, String redirectUri) {
    String googleAccessToken = fetchGoogleToken(code, redirectUri);
    Map<String, Object> userInfo = fetchGoogleUserInfo(googleAccessToken);
    return loginFromUserInfo(userInfo);
  }

  @Override
  public TokenResponse googleLoginWithIdToken(String idToken) {
    Map<String, Object> tokenInfo = fetchGoogleTokenInfo(idToken);

    String aud = (String) tokenInfo.get("aud");
    if (aud == null || !(aud.equals(clientId) || (!androidClientId.isBlank() && aud.equals(androidClientId)))) {
      log.warn("구글 idToken aud 불일치: {}", aud);
      throw new CustomException(ErrorCode.INVALID_TOKEN);
    }

    return loginFromUserInfo(tokenInfo);
  }

  private TokenResponse loginFromUserInfo(Map<String, Object> userInfo) {
    String googleId = String.valueOf(userInfo.getOrDefault("id", userInfo.get("sub")));
    String loginId = "google_" + googleId;
    String nickNm = (String) userInfo.getOrDefault("name", "구글유저");
    String profileImageUrl = (String) userInfo.getOrDefault("picture", null);

    String email = (String) userInfo.getOrDefault("email", null);

    Member member = memberRepository.findByLoginIdAndDelYn(loginId, "N")
        .orElseGet(() -> createGoogleMember(loginId, nickNm, profileImageUrl, email));

    // 재로그인 시 이메일/프로필 최신 동기화
    member.updateSocialProfile(email, profileImageUrl);

    return buildTokenResponse(member);
  }

  private Member createGoogleMember(String loginId, String nickNm, String profileImageUrl, String email) {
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
        .serviceType("G")
        .email(email)
        .socialProfileUrl(profileImageUrl)
        .build();

    return memberRepository.save(member);
  }

  @SuppressWarnings("unchecked")
  private String fetchGoogleToken(String code, String redirectUri) {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

    MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
    body.add("grant_type", "authorization_code");
    body.add("client_id", clientId);
    body.add("client_secret", clientSecret);
    body.add("redirect_uri", redirectUri);
    body.add("code", code);

    log.debug("구글 토큰 요청: clientId={}, redirectUri={}", clientId, redirectUri);
    try {
      ResponseEntity<Map> response = restTemplate.postForEntity(
          "https://oauth2.googleapis.com/token",
          new HttpEntity<>(body, headers),
          Map.class
      );
      String accessToken = (String) response.getBody().get("access_token");
      if (accessToken == null) {
        log.error("구글 토큰 응답에 access_token 없음: {}", response.getBody());
        throw new RuntimeException("구글 토큰 발급 실패");
      }
      return accessToken;
    } catch (HttpClientErrorException e) {
      log.error("구글 토큰 교환 실패 [{}] body=[{}]",
          e.getStatusCode(),
          e.getResponseBodyAsString(StandardCharsets.UTF_8));
      throw new RuntimeException("구글 인증 실패");
    } catch (Exception e) {
      log.error("구글 토큰 요청 예외: {}", e.getMessage(), e);
      throw new RuntimeException("구글 인증 실패");
    }
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> fetchGoogleUserInfo(String googleAccessToken) {
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(googleAccessToken);

    ResponseEntity<Map> response = restTemplate.exchange(
        "https://www.googleapis.com/oauth2/v2/userinfo",
        HttpMethod.GET,
        new HttpEntity<>(headers),
        Map.class
    );

    return response.getBody();
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> fetchGoogleTokenInfo(String idToken) {
    try {
      ResponseEntity<Map> response = restTemplate.getForEntity(
          "https://oauth2.googleapis.com/tokeninfo?id_token=" + idToken,
          Map.class
      );
      return response.getBody();
    } catch (HttpClientErrorException e) {
      log.warn("구글 idToken 검증 실패 [{}]", e.getStatusCode());
      throw new CustomException(ErrorCode.INVALID_TOKEN);
    }
  }

  private TokenResponse buildTokenResponse(Member member) {
    String accessToken = jwtTokenProvider.generateAccessToken(member.getId(), member.getLoginId());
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
