package com.diaply.auth.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

  private static final String SECRET = "test-secret-key-minimum-256-bits-for-testing-purposes-only-0123456789";
  private final JwtTokenProvider provider = new JwtTokenProvider(SECRET, 3_600_000L, 2_592_000_000L);

  // 예전에는 두 토큰이 같은 내용이라 30일짜리 refresh 토큰을 Bearer 로 넣어도 모든 API 가 열렸다.
  @Test
  void refresh_토큰은_access_토큰으로_통하지_않는다() {
    String refresh = provider.generateRefreshToken("U0001", "kakao_1");

    assertThat(provider.validateAccessToken(refresh)).isFalse();
    assertThat(provider.validateRefreshToken(refresh)).isTrue();
  }

  @Test
  void access_토큰은_refresh_토큰으로_통하지_않는다() {
    String access = provider.generateAccessToken("U0001", "kakao_1");

    assertThat(provider.validateAccessToken(access)).isTrue();
    assertThat(provider.validateRefreshToken(access)).isFalse();
  }

  // typ 도입 전에 발급된 refresh 토큰(최대 30일)은 refresh 에만 쓸 수 있어야 배포 때 전원이 로그아웃되지 않는다.
  @Test
  void typ_없는_구버전_토큰은_refresh_에만_통한다() {
    String legacy = Jwts.builder()
        .subject("U0001")
        .expiration(new Date(System.currentTimeMillis() + 60_000))
        .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
        .compact();

    assertThat(provider.validateAccessToken(legacy)).isFalse();
    assertThat(provider.validateRefreshToken(legacy)).isTrue();
  }

  @Test
  void 같은_순간에_만든_refresh_토큰도_서로_다르다() {
    assertThat(provider.generateRefreshToken("U0001", "kakao_1"))
        .isNotEqualTo(provider.generateRefreshToken("U0001", "kakao_1"));
  }
}
