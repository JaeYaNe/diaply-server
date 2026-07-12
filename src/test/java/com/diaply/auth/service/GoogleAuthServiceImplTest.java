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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GoogleAuthServiceImplTest {

  @Mock
  private MemberRepository memberRepository;
  @Mock
  private JwtTokenProvider jwtTokenProvider;
  @Mock
  private RefreshTokenRepository refreshTokenRepository;
  @Mock
  private RestTemplate restTemplate;

  private GoogleAuthServiceImpl googleAuthService;

  @BeforeEach
  void setUp() {
    googleAuthService = new GoogleAuthServiceImpl(memberRepository, jwtTokenProvider, refreshTokenRepository, restTemplate);
    ReflectionTestUtils.setField(googleAuthService, "clientId", "web-client-id");
    ReflectionTestUtils.setField(googleAuthService, "clientSecret", "secret");
    ReflectionTestUtils.setField(googleAuthService, "androidClientId", "android-client-id");
    ReflectionTestUtils.setField(googleAuthService, "refreshExpirationMs", 2_592_000_000L);
  }

  @Test
  void aud가_웹클라이언트ID와_일치하면_기존회원으로_로그인된다() {
    Map<String, Object> tokenInfo = Map.of(
        "sub", "998877",
        "aud", "web-client-id",
        "email", "test@gmail.com",
        "name", "구글유저"
    );
    when(restTemplate.getForEntity(
        eq("https://oauth2.googleapis.com/tokeninfo?id_token=valid-id-token"),
        eq(Map.class)
    )).thenReturn(ResponseEntity.ok(tokenInfo));

    Member existing = Member.builder()
        .id("U0002")
        .loginId("google_998877")
        .pw("")
        .nickNm("구글유저")
        .serviceType("G")
        .build();
    when(memberRepository.findByLoginIdAndDelYn("google_998877", "N")).thenReturn(Optional.of(existing));
    when(jwtTokenProvider.generateAccessToken(any(), any())).thenReturn("access-jwt");
    when(jwtTokenProvider.generateRefreshToken(any(), any())).thenReturn("refresh-jwt");
    when(refreshTokenRepository.findById("U0002")).thenReturn(Optional.empty());

    TokenResponse token = googleAuthService.googleLoginWithIdToken("valid-id-token");

    assertThat(token.getUserId()).isEqualTo("U0002");
    verify(memberRepository, never()).save(any());
  }

  @Test
  void aud가_허용된_클라이언트ID목록에_없으면_401_예외를_던진다() {
    Map<String, Object> tokenInfo = Map.of(
        "sub", "998877",
        "aud", "unknown-client-id",
        "email", "test@gmail.com"
    );
    when(restTemplate.getForEntity(
        eq("https://oauth2.googleapis.com/tokeninfo?id_token=tampered-id-token"),
        eq(Map.class)
    )).thenReturn(ResponseEntity.ok(tokenInfo));

    assertThatThrownBy(() -> googleAuthService.googleLoginWithIdToken("tampered-id-token"))
        .isInstanceOf(CustomException.class)
        .satisfies(e -> assertThat(((CustomException) e).getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED));

    verifyNoInteractions(memberRepository);
  }
}
