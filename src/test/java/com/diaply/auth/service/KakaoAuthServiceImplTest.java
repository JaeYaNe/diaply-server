package com.diaply.auth.service;

import com.diaply.auth.dto.TokenResponse;
import com.diaply.auth.jwt.JwtTokenProvider;
import com.diaply.auth.repository.RefreshTokenRepository;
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

  @Mock
  private MemberRepository memberRepository;
  @Mock
  private JwtTokenProvider jwtTokenProvider;
  @Mock
  private RefreshTokenRepository refreshTokenRepository;
  @Mock
  private RestTemplate restTemplate;

  private KakaoAuthServiceImpl kakaoAuthService;

  @BeforeEach
  void setUp() {
    kakaoAuthService = new KakaoAuthServiceImpl(memberRepository, jwtTokenProvider, refreshTokenRepository, restTemplate);
    ReflectionTestUtils.setField(kakaoAuthService, "clientId", "test-client-id");
    ReflectionTestUtils.setField(kakaoAuthService, "clientSecret", "");
    ReflectionTestUtils.setField(kakaoAuthService, "appId", "");
    ReflectionTestUtils.setField(kakaoAuthService, "refreshExpirationMs", 2_592_000_000L);
  }

  @Test
  void 기존_회원이면_카카오_액세스토큰으로_바로_로그인된다() {
    Map<String, Object> kakaoUserInfo = Map.of(
        "id", 12345L,
        "properties", Map.of("nickname", "테스트유저"),
        "kakao_account", Map.of("email", "test@kakao.com")
    );
    when(restTemplate.exchange(
        eq("https://kapi.kakao.com/v2/user/me"),
        eq(HttpMethod.GET),
        any(),
        eq(Map.class)
    )).thenReturn(org.springframework.http.ResponseEntity.ok(kakaoUserInfo));

    Member existing = Member.builder()
        .id("U0001")
        .loginId("kakao_12345")
        .pw("")
        .nickNm("테스트유저")
        .serviceType("K")
        .build();
    when(memberRepository.findByLoginIdAndDelYn("kakao_12345", "N")).thenReturn(Optional.of(existing));
    when(jwtTokenProvider.generateAccessToken(any(), any())).thenReturn("access-jwt");
    when(jwtTokenProvider.generateRefreshToken(any(), any())).thenReturn("refresh-jwt");
    when(refreshTokenRepository.findById("U0001")).thenReturn(Optional.empty());

    TokenResponse token = kakaoAuthService.kakaoLoginWithToken("valid-kakao-access-token");

    assertThat(token.getUserId()).isEqualTo("U0001");
    assertThat(token.getAccessToken()).isEqualTo("access-jwt");
    verify(memberRepository, never()).save(any());
  }

  @Test
  void 유효하지_않은_카카오_액세스토큰이면_401_예외를_던진다() {
    when(restTemplate.exchange(
        eq("https://kapi.kakao.com/v2/user/me"),
        eq(HttpMethod.GET),
        any(),
        eq(Map.class)
    )).thenThrow(HttpClientErrorException.create(HttpStatus.UNAUTHORIZED, "Unauthorized", HttpHeaders.EMPTY, null, null));

    assertThatThrownBy(() -> kakaoAuthService.kakaoLoginWithToken("invalid-token"))
        .isInstanceOf(CustomException.class)
        .satisfies(e -> assertThat(((CustomException) e).getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED));

    verifyNoInteractions(memberRepository);
  }

  @Test
  void 카카오_토큰_발급_앱이_설정된_appId와_다르면_401_예외를_던진다() {
    ReflectionTestUtils.setField(kakaoAuthService, "appId", "our-app-id");

    when(restTemplate.exchange(
        eq("https://kapi.kakao.com/v1/user/access_token_info"),
        eq(HttpMethod.GET),
        any(),
        eq(Map.class)
    )).thenReturn(org.springframework.http.ResponseEntity.ok(Map.of("id", 999L, "app_id", 777)));

    assertThatThrownBy(() -> kakaoAuthService.kakaoLoginWithToken("other-app-token"))
        .isInstanceOf(CustomException.class)
        .satisfies(e -> assertThat(((CustomException) e).getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED));

    verify(restTemplate, never()).exchange(
        eq("https://kapi.kakao.com/v2/user/me"),
        eq(HttpMethod.GET),
        any(),
        eq(Map.class)
    );
    verifyNoInteractions(memberRepository);
  }
}
