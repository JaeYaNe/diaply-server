package com.diaply.common.exception;

import com.diaply.common.dto.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Set;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(CustomException.class)
  public ResponseEntity<ApiResponse<Void>> handleCustomException(CustomException e) {
    log.warn("CustomException: {} - {}", e.getCode(), e.getMessage());
    return ResponseEntity.status(e.getStatus()).body(ApiResponse.fail(e.getMessage()));
  }

  @ExceptionHandler(BindException.class)
  public ResponseEntity<ApiResponse<Void>> handleBindException(BindException e) {
    String message = e.getBindingResult().getFieldErrors().stream()
        .findFirst()
        .map(fe -> fe.getDefaultMessage())
        .orElse("입력값이 올바르지 않습니다.");
    return ResponseEntity.badRequest().body(ApiResponse.fail(message));
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(ConstraintViolationException e) {
    String message = e.getConstraintViolations().stream()
        .findFirst()
        .map(v -> v.getMessage())
        .orElse("입력값이 올바르지 않습니다.");
    return ResponseEntity.badRequest().body(ApiResponse.fail(message));
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiResponse<Void>> handleNotReadable(HttpMessageNotReadableException e) {
    return ResponseEntity.badRequest().body(ApiResponse.fail("요청 본문 형식이 올바르지 않습니다."));
  }

  /**
   * 잘못된 HTTP 메서드로 들어온 요청. 클라이언트 잘못이므로 405로 답한다.
   *
   * <p>이 처리가 없으면 아래 Exception 핸들러가 받아 500 + "Unhandled exception" 스택트레이스를
   * 남겼다. 호출한 쪽은 서버 장애로 오해하고, 로그에서는 진짜 장애가 묻힌다.
   */
  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<ApiResponse<Void>> handleMethodNotSupported(
      HttpRequestMethodNotSupportedException e) {
    log.warn("지원하지 않는 메서드: {} (허용: {})", e.getMethod(), e.getSupportedHttpMethods());
    ResponseEntity.BodyBuilder builder = ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED);
    Set<HttpMethod> allowed = e.getSupportedHttpMethods();
    // 허용 메서드를 Allow 헤더로 알려주는 것이 HTTP 규약이다.
    if (allowed != null && !allowed.isEmpty()) {
      builder.allow(allowed.toArray(new HttpMethod[0]));
    }
    return builder.body(ApiResponse.fail("지원하지 않는 요청 방식입니다."));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse<Void>> handleException(Exception e) {
    log.error("Unhandled exception", e);
    return ResponseEntity.internalServerError().body(ApiResponse.fail("서버 오류가 발생했습니다."));
  }
}
