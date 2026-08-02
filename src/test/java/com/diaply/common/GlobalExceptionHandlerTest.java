package com.diaply.common;

import com.diaply.common.dto.ApiResponse;
import com.diaply.common.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 클라이언트 잘못은 4xx 로 답해야 한다. 5xx 로 답하면 호출한 쪽이 서버 장애로 오해하고,
 * 서버 로그에도 스택트레이스가 쌓여 진짜 장애가 묻힌다.
 *
 * <p>실제로 운영 로그에서 발견했다 — 잘못된 메서드로 호출한 요청이
 * "Unhandled exception" 으로 기록되며 500 을 반환하고 있었다.
 */
class GlobalExceptionHandlerTest {

  private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

  @Test
  void 지원하지_않는_메서드는_405로_답한다() {
    var e = new HttpRequestMethodNotSupportedException("GET", java.util.List.of("POST"));

    ResponseEntity<ApiResponse<Void>> res = handler.handleMethodNotSupported(e);

    assertThat(res.getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
    assertThat(res.getBody()).isNotNull();
    assertThat(res.getBody().isSuccess()).isFalse();
  }

  /** 허용 메서드를 Allow 헤더로 알려주는 것이 HTTP 규약이다. */
  @Test
  void 허용_메서드를_Allow_헤더로_알려준다() {
    var e = new HttpRequestMethodNotSupportedException("GET", java.util.List.of("POST", "PUT"));

    ResponseEntity<ApiResponse<Void>> res = handler.handleMethodNotSupported(e);

    assertThat(res.getHeaders().getAllow())
        .containsExactlyInAnyOrder(org.springframework.http.HttpMethod.POST,
            org.springframework.http.HttpMethod.PUT);
  }

  @Test
  void 허용_메서드_정보가_없어도_405를_유지한다() {
    var e = new HttpRequestMethodNotSupportedException("GET");

    ResponseEntity<ApiResponse<Void>> res = handler.handleMethodNotSupported(e);

    assertThat(res.getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
  }

  @Test
  void 그_밖의_예외는_여전히_500이다() {
    ResponseEntity<ApiResponse<Void>> res = handler.handleException(new IllegalStateException("boom"));

    assertThat(res.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
  }
}
