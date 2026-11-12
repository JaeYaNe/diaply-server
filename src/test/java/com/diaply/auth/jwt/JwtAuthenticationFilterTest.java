package com.diaply.auth.jwt;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

  @Mock
  private JwtTokenProvider jwtTokenProvider;

  @Mock
  private UserDetailsService userDetailsService;

  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
  }

  private MockHttpServletRequest requestWithToken() {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("Authorization", "Bearer token");
    return request;
  }

  @Test
  void 유효한_토큰이면_인증을_넣는다() throws Exception {
    when(jwtTokenProvider.validateAccessToken("token")).thenReturn(true);
    when(jwtTokenProvider.getUserIdFromToken("token")).thenReturn("U0001");
    when(userDetailsService.loadUserByUsername("U0001"))
        .thenReturn(new User("U0001", "", List.of()));

    new JwtAuthenticationFilter(jwtTokenProvider, userDetailsService)
        .doFilter(requestWithToken(), new MockHttpServletResponse(), new MockFilterChain());

    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
  }

  // 탈퇴한 회원의 토큰은 형식만 멀쩡하다. 조회에서 터뜨리면 401 대신 500 이 나가
  // 클라이언트가 "서버 장애" 로 읽는다.
  @Test
  void 회원이_없으면_인증_없이_통과시킨다() throws Exception {
    when(jwtTokenProvider.validateAccessToken("token")).thenReturn(true);
    when(jwtTokenProvider.getUserIdFromToken("token")).thenReturn("U0002");
    when(userDetailsService.loadUserByUsername("U0002"))
        .thenThrow(new UsernameNotFoundException("회원 없음"));

    JwtAuthenticationFilter filter =
        new JwtAuthenticationFilter(jwtTokenProvider, userDetailsService);

    assertThatCode(() -> filter.doFilter(
        requestWithToken(), new MockHttpServletResponse(), new MockFilterChain()))
        .doesNotThrowAnyException();
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
  }
}
