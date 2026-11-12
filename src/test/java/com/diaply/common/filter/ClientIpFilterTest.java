package com.diaply.common.filter;

import org.junit.jupiter.api.Test;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class ClientIpFilterTest {

  private final ClientIpFilter filter = new ClientIpFilter();

  @Test
  void runsAfterForwardedHeaderFilter() {
    // ForwardedHeaderFilter (HIGHEST_PRECEDENCE) would otherwise reapply the spoofable X-Forwarded-For
    assertThat(ClientIpFilter.class.getAnnotation(Order.class).value())
        .isGreaterThan(Ordered.HIGHEST_PRECEDENCE);
  }

  @Test
  void usesCloudflareHeaderAndIgnoresForwardedFor() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setRemoteAddr("198.51.100.1");
    request.addHeader("X-Forwarded-For", "203.0.113.99");
    request.addHeader(ClientIpFilter.HEADER, "203.0.113.7");
    MockFilterChain chain = new MockFilterChain();

    filter.doFilter(request, new MockHttpServletResponse(), chain);

    assertThat(chain.getRequest().getRemoteAddr()).isEqualTo("203.0.113.7");
  }

  @Test
  void keepsRemoteAddrWithoutCloudflareHeader() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setRemoteAddr("127.0.0.1");
    MockFilterChain chain = new MockFilterChain();

    filter.doFilter(request, new MockHttpServletResponse(), chain);

    assertThat(chain.getRequest().getRemoteAddr()).isEqualTo("127.0.0.1");
  }
}
