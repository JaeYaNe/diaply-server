package com.diaply.auth.service;

import com.diaply.auth.dto.TokenResponse;
import com.diaply.common.exception.CustomException;
import com.diaply.member.entity.Member;
import com.diaply.member.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KakaoAuthServiceImplTest {

  private static final String TOKEN_INFO = "https://kapi.kakao.com/v1/user/access_token_info";
  private static final String USER_ME = "https://kapi.kakao.com/v2/user/me";

  @Mock
  private MemberRepository memberRepository;
  @Mock
  private AuthService authService;
  @Mock
  private RestTemplate restTemplate;

  private KakaoAuthServiceImpl kakaoAuthService;

  @BeforeEach
  void setUp() {
    kakaoAuthService = new KakaoAuthServiceImpl(memberRepository, authService, restTemplate);
    ReflectionTestUtils.setField(kakaoAuthService, "clientId", "test-client-id");
    ReflectionTestUtils.setField(kakaoAuthService, "clientSecret", "");
    ReflectionTestUtils.setField(kakaoAuthService, "appId", "777");
  }

  private void stubTokenAppId(long appId) {
    when(restTemplate.exchange(eq(TOKEN_INFO), eq(HttpMethod.GET), any(), eq(Map.class)))
        .thenReturn(ResponseEntity.ok(Map.of("id", 999L, "app_id", appId)));
  }

  private Member stubExistingMember() {
    when(restTemplate.exchange(eq(USER_ME), eq(HttpMethod.GET), any(), eq(Map.class)))
        .thenReturn(ResponseEntity.ok(Map.of(
            "id", 12345L,
            "properties", Map.of("nickname", "테스트유저"),
            "kakao_account", Map.of("email", "test@kakao.com"))));
    Member existing = Member.builder()
        .id("U0001")
        .loginId("kakao_12345")
        .pw("")
        .nickNm("테스트유저")
        .serviceType("K")
        .build();
    when(memberRepository.findByLoginIdAndDelYn("kakao_12345", "N")).thenReturn(Optional.of(existing));
    when(authService.issueTokens(existing))
        .thenReturn(TokenResponse.builder().userId("U0001").accessToken("access-jwt").build());
    return existing;
  }

  private static void assertUnauthorized(Throwable e) {
    assertThat(e).isInstanceOf(CustomException.class);
    assertThat(((CustomException) e).getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
  }

  @Test
  void 우리_앱_토큰이면_기존_회원으로_로그인된다() {
    stubTokenAppId(777L);
    stubExistingMember();

    TokenResponse token = kakaoAuthService.kakaoLoginWithToken("valid-kakao-access-token");

    assertThat(token.getUserId()).isEqualTo("U0001");
    assertThat(token.getAccessToken()).isEqualTo("access-jwt");
    verify(memberRepository, never()).save(any());
  }

  @Test
  void 유효하지_않은_카카오_액세스토큰이면_401_예외를_던진다() {
    when(restTemplate.exchange(eq(TOKEN_INFO), eq(HttpMethod.GET), any(), eq(Map.class)))
        .thenThrow(HttpClientErrorException.create(HttpStatus.UNAUTHORIZED, "Unauthorized", HttpHeaders.EMPTY, null, null));

    assertThatThrownBy(() -> kakaoAuthService.kakaoLoginWithToken("invalid-token"))
        .satisfies(KakaoAuthServiceImplTest::assertUnauthorized);
    verifyNoInteractions(memberRepository);
  }

  @Test
  void 카카오_토큰_발급_앱이_설정된_appId와_다르면_401_예외를_던진다() {
    stubTokenAppId(123L);

    assertThatThrownBy(() -> kakaoAuthService.kakaoLoginWithToken("other-app-token"))
        .satisfies(KakaoAuthServiceImplTest::assertUnauthorized);
    verify(restTemplate, never()).exchange(eq(USER_ME), eq(HttpMethod.GET), any(), eq(Map.class));
    verifyNoInteractions(memberRepository);
  }

  // 예전에는 값이 없으면 검증을 건너뛰어, 다른 카카오 앱이 받은 토큰으로 남의 계정에 들어올 수 있었다.
  @Test
  void appId가_설정되지_않으면_모바일_로그인을_거절한다() {
    ReflectionTestUtils.setField(kakaoAuthService, "appId", "");

    assertThatThrownBy(() -> kakaoAuthService.kakaoLoginWithToken("any-token"))
        .satisfies(KakaoAuthServiceImplTest::assertUnauthorized);
    verifyNoInteractions(restTemplate, memberRepository);
  }

  @Test
  void 웹_code_로그인은_appId_없이도_된다() {
    ReflectionTestUtils.setField(kakaoAuthService, "appId", "");
    when(restTemplate.postForEntity(eq("https://kauth.kakao.com/oauth/token"), any(), eq(Map.class)))
        .thenReturn(ResponseEntity.ok(Map.of("access_token", "kakao-at")));
    stubExistingMember();

    TokenResponse token = kakaoAuthService.kakaoLogin("code", "https://diaply.today/oauth/kakao/callback");

    assertThat(token.getUserId()).isEqualTo("U0001");
    verify(restTemplate, never()).exchange(eq(TOKEN_INFO), any(), any(), eq(Map.class));
  }

  @Test
  void 만료된_code는_500이_아니라_401이다() {
    when(restTemplate.postForEntity(eq("https://kauth.kakao.com/oauth/token"), any(), eq(Map.class)))
        .thenThrow(HttpClientErrorException.create(HttpStatus.BAD_REQUEST, "Bad Request", HttpHeaders.EMPTY, null, null));

    assertThatThrownBy(() -> kakaoAuthService.kakaoLogin("expired", "https://diaply.today/oauth/kakao/callback"))
        .satisfies(KakaoAuthServiceImplTest::assertUnauthorized);
  }
}
