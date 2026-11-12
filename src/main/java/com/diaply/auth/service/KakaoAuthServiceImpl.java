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

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class KakaoAuthServiceImpl implements KakaoAuthService {

  private final MemberRepository memberRepository;
  private final AuthService authService;
  private final RestTemplate restTemplate;

  @Value("${kakao.client-id}")
  private String clientId;

  @Value("${kakao.client-secret:}")
  private String clientSecret;

  @Value("${kakao.app-id:}")
  private String appId;

  @Override
  public TokenResponse kakaoLogin(String code, String redirectUri) {
    // 우리 client_id 로 직접 교환한 토큰이라 app_id 검증이 필요 없다.
    return loginWithVerifiedToken(fetchKakaoToken(code, redirectUri));
  }

  @Override
  public TokenResponse kakaoLoginWithToken(String kakaoAccessToken) {
    validateTokenAppId(kakaoAccessToken);
    return loginWithVerifiedToken(kakaoAccessToken);
  }

  private TokenResponse loginWithVerifiedToken(String kakaoAccessToken) {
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

    return authService.issueTokens(member);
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
      // 만료·재사용된 code 는 사용자 쪽 문제다. 500 이면 서버 장애로 읽힌다.
      throw new CustomException(ErrorCode.INVALID_TOKEN);
    } catch (Exception e) {
      log.error("카카오 토큰 요청 예외: {}", e.getMessage(), e);
      throw new RuntimeException("카카오 인증 실패");
    }
  }

  // 앱이 보낸 토큰이 우리 앱에서 발급됐는지 본다(구글 aud 검증과 대칭).
  // 값이 없을 때 건너뛰면 다른 카카오 앱이 받은 토큰으로 남의 계정에 들어올 수 있다.
  @SuppressWarnings("unchecked")
  private void validateTokenAppId(String kakaoAccessToken) {
    if (appId.isBlank()) {
      log.error("kakao.app-id(KAKAO_APP_ID) 미설정 - 모바일 카카오 로그인을 거절한다");
      throw new CustomException(ErrorCode.INVALID_TOKEN);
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
}
