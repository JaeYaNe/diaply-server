package com.diaply.auth.service;

import com.diaply.auth.dto.TokenResponse;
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
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class GoogleAuthServiceImpl implements GoogleAuthService {

  private final MemberRepository memberRepository;
  private final AuthService authService;
  private final RestTemplate restTemplate;

  @Value("${google.client-id}")
  private String clientId;

  @Value("${google.client-secret}")
  private String clientSecret;

  @Value("${google.android-client-id:}")
  private String androidClientId;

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

    return authService.issueTokens(member);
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
      // 만료·재사용된 code 는 사용자 쪽 문제다. 500 이면 서버 장애로 읽힌다.
      throw new CustomException(ErrorCode.INVALID_TOKEN);
    } catch (Exception e) {
      log.error("구글 토큰 요청 예외: {}", e.getMessage(), e);
      throw new RuntimeException("구글 인증 실패");
    }
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> fetchGoogleUserInfo(String googleAccessToken) {
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(googleAccessToken);

    try {
      ResponseEntity<Map> response = restTemplate.exchange(
          "https://www.googleapis.com/oauth2/v2/userinfo",
          HttpMethod.GET,
          new HttpEntity<>(headers),
          Map.class
      );
      return response.getBody();
    } catch (HttpClientErrorException e) {
      log.warn("구글 사용자 정보 조회 실패 [{}]", e.getStatusCode());
      throw new CustomException(ErrorCode.INVALID_TOKEN);
    }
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
}
