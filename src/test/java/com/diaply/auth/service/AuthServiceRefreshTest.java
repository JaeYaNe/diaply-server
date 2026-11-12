package com.diaply.auth.service;

import com.diaply.auth.dto.TokenResponse;
import com.diaply.auth.entity.RefreshToken;
import com.diaply.auth.jwt.JwtTokenProvider;
import com.diaply.auth.repository.RefreshTokenRepository;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.member.entity.Member;
import com.diaply.member.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 웹과 앱에서 같이 로그인해도 서로를 로그아웃시키면 안 된다.
 *
 * <p>예전에는 refresh 토큰을 회원당 1행에 덮어써서, 앱 로그인 뒤 웹이 refresh 하면 해시가 안 맞아
 * 재사용 공격으로 판단하고 행을 지웠다.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceRefreshTest {

  private static final String SECRET = "test-secret-key-minimum-256-bits-for-testing-purposes-only-0123456789";

  @Mock MemberRepository memberRepository;
  @Mock PasswordEncoder passwordEncoder;
  @Mock RefreshTokenRepository refreshTokenRepository;

  private final Map<String, RefreshToken> rows = new HashMap<>();
  private final Member member = Member.builder().id("U0001").loginId("kakao_1").pw("").nickNm("민재").build();
  private AuthServiceImpl authService;

  @BeforeEach
  void setUp() {
    JwtTokenProvider jwt = new JwtTokenProvider(SECRET, 3_600_000L, 2_592_000_000L);
    authService = new AuthServiceImpl(memberRepository, passwordEncoder, jwt, refreshTokenRepository);
    ReflectionTestUtils.setField(authService, "refreshExpirationMs", 2_592_000_000L);

    // in-memory table keyed by token hash, like tb_refresh_token after V5
    lenient().when(refreshTokenRepository.save(any())).thenAnswer(inv -> {
      RefreshToken rt = inv.getArgument(0);
      rows.put(rt.getTokenHash(), rt);
      return rt;
    });
    lenient().when(refreshTokenRepository.findById(anyString()))
        .thenAnswer(inv -> Optional.ofNullable(rows.get(inv.<String>getArgument(0))));
    lenient().doAnswer(inv -> rows.remove(inv.<RefreshToken>getArgument(0).getTokenHash()))
        .when(refreshTokenRepository).delete(any());
    lenient().doAnswer(inv -> { rows.clear(); return null; })
        .when(refreshTokenRepository).deleteAllByUserId("U0001");
    lenient().when(memberRepository.findById("U0001")).thenReturn(Optional.of(member));
  }

  @Test
  void 두_기기의_refresh_토큰이_각자_동작한다() {
    TokenResponse web = authService.issueTokens(member);
    TokenResponse app = authService.issueTokens(member);

    TokenResponse webNext = authService.refresh(web.getRefreshToken());
    TokenResponse appNext = authService.refresh(app.getRefreshToken());

    assertThat(webNext.getAccessToken()).isNotBlank();
    assertThat(appNext.getAccessToken()).isNotBlank();
    assertThat(rows).hasSize(2);
  }

  @Test
  void 이미_회전된_토큰이_다시_오면_모든_기기를_끊는다() {
    TokenResponse web = authService.issueTokens(member);
    authService.issueTokens(member);
    authService.refresh(web.getRefreshToken());

    assertThatThrownBy(() -> authService.refresh(web.getRefreshToken()))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.INVALID_TOKEN.getCode());
    assertThat(rows).isEmpty();
  }

  @Test
  void access_토큰으로는_refresh_할_수_없고_다른_기기도_끊지_않는다() {
    TokenResponse web = authService.issueTokens(member);

    assertThatThrownBy(() -> authService.refresh(web.getAccessToken()))
        .isInstanceOf(CustomException.class);
    assertThat(rows).hasSize(1);
  }

  @Test
  void 로그아웃은_그_기기_토큰만_지운다() {
    TokenResponse web = authService.issueTokens(member);
    TokenResponse app = authService.issueTokens(member);

    authService.logout("U0001", web.getRefreshToken());

    assertThat(rows).hasSize(1);
    assertThat(authService.refresh(app.getRefreshToken()).getAccessToken()).isNotBlank();
  }

  @Test
  void 만료된_토큰은_지우고_거절한다() {
    TokenResponse web = authService.issueTokens(member);
    RefreshToken row = rows.values().iterator().next();
    ReflectionTestUtils.setField(row, "expiresAt", LocalDateTime.now().minusSeconds(1));

    assertThatThrownBy(() -> authService.refresh(web.getRefreshToken()))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.REFRESH_TOKEN_EXPIRED.getCode());
    assertThat(rows).isEmpty();
  }
}
