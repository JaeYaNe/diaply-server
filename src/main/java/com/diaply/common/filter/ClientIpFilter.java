package com.diaply.common.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * getRemoteAddr() 를 Cloudflare 가 넣는 CF-Connecting-IP 로 바꾼다(로그인 시도 제한의 키).
 * X-Forwarded-For 맨 앞 값은 클라이언트가 위조할 수 있다. Cloudflare 는 클라이언트가 보낸
 * CF-Connecting-IP 를 거부하고, API 포트는 localhost 에만 열려 있어 이 헤더는 터널을 거친 값뿐이다.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1) // after ForwardedHeaderFilter, which would reapply X-Forwarded-For
public class ClientIpFilter extends OncePerRequestFilter {

  static final String HEADER = "CF-Connecting-IP";

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
      FilterChain chain) throws ServletException, IOException {
    String ip = request.getHeader(HEADER);
    if (ip == null || ip.isBlank()) {
      chain.doFilter(request, response);
      return;
    }
    chain.doFilter(new HttpServletRequestWrapper(request) {
      @Override
      public String getRemoteAddr() {
        return ip.trim();
      }
    }, response);
  }
}
