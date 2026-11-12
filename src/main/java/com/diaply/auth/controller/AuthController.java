package com.diaply.auth.controller;

import com.diaply.auth.dto.LoginRequest;
import com.diaply.auth.dto.MobileGoogleLoginRequest;
import com.diaply.auth.dto.MobileKakaoLoginRequest;
import com.diaply.auth.dto.SignupRequest;
import com.diaply.auth.dto.TokenResponse;
import com.diaply.auth.service.AuthService;
import com.diaply.auth.service.GoogleAuthService;
import com.diaply.auth.service.KakaoAuthService;
import com.diaply.auth.service.LoginAttemptService;
import com.diaply.common.dto.ApiResponse;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@Tag(name = "인증", description = "회원가입 / 로그인 / 토큰 갱신")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

  private static final String REFRESH_COOKIE = "refreshToken";
  private static final String COOKIE_PATH = "/api/auth";

  private final AuthService authService;
  private final KakaoAuthService kakaoAuthService;
  private final GoogleAuthService googleAuthService;
  private final LoginAttemptService loginAttemptService;

  @Value("${jwt.refresh-expiration-ms}")
  private long refreshExpirationMs;

  // 로컬(http) 개발에서는 Secure 쿠키가 설정되지 않으므로 프로파일에서 false로 내릴 수 있게 한다. 기본은 프로덕션 안전값 true.
  @Value("${auth.refresh-cookie.secure:true}")
  private boolean cookieSecure;

  private ResponseEntity<ApiResponse<TokenResponse>> withRefreshCookie(
      ApiResponse<TokenResponse> body, TokenResponse token) {
    ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE, token.getRefreshToken())
        .httpOnly(true)
        .secure(cookieSecure)
        .sameSite("Lax")
        .path(COOKIE_PATH)
        .maxAge(Duration.ofMillis(refreshExpirationMs))
        .build();
    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, cookie.toString())
        .body(body);
  }

  private static String pick(String cookieToken, String headerToken) {
    return (cookieToken != null && !cookieToken.isBlank()) ? cookieToken : headerToken;
  }

  @Operation(summary = "회원가입")
  @PostMapping("/signup")
  public ResponseEntity<ApiResponse<TokenResponse>> signup(@Valid @RequestBody SignupRequest request) {
    TokenResponse token = authService.signup(request);
    return withRefreshCookie(ApiResponse.ok("회원가입 완료", token), token);
  }

  @Operation(summary = "로그인")
  @PostMapping("/login")
  public ResponseEntity<ApiResponse<TokenResponse>> login(
      @Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
    String ip = httpRequest.getRemoteAddr();
    if (loginAttemptService.isBlocked(ip)) {
      throw new CustomException(ErrorCode.LOGIN_ATTEMPTS_EXCEEDED);
    }
    try {
      TokenResponse token = authService.login(request);
      loginAttemptService.reset(ip);
      return withRefreshCookie(ApiResponse.ok(token), token);
    } catch (CustomException e) {
      loginAttemptService.recordFailure(ip);
      throw e;
    }
  }

  @Operation(summary = "토큰 갱신", description = "refresh 토큰은 httpOnly 쿠키에서 읽고, 없으면 레거시 헤더로 fallback")
  @PostMapping("/refresh")
  public ResponseEntity<ApiResponse<TokenResponse>> refresh(
      @CookieValue(name = REFRESH_COOKIE, required = false) String cookieToken,
      @RequestHeader(name = "Refresh-Token", required = false) String headerToken) {
    String refreshToken = pick(cookieToken, headerToken);
    if (refreshToken == null || refreshToken.isBlank()) {
      throw new CustomException(ErrorCode.REFRESH_TOKEN_NOT_FOUND);
    }
    TokenResponse token = authService.refresh(refreshToken);
    return withRefreshCookie(ApiResponse.ok(token), token);
  }

  @Operation(summary = "아이디 중복 확인")
  @GetMapping("/check-id")
  public ResponseEntity<ApiResponse<Boolean>> checkId(@RequestParam String loginId) {
    boolean available = !authService.existsByLoginId(loginId);
    return ResponseEntity.ok(ApiResponse.ok(available ? "사용 가능한 아이디입니다" : "이미 사용 중인 아이디입니다", available));
  }

  @Operation(summary = "카카오 로그인")
  @GetMapping("/kakao")
  public ResponseEntity<ApiResponse<TokenResponse>> kakaoLogin(
      @RequestParam String code,
      @RequestParam String redirectUri) {
    TokenResponse token = kakaoAuthService.kakaoLogin(code, redirectUri);
    return withRefreshCookie(ApiResponse.ok(token), token);
  }

  @Operation(summary = "구글 로그인")
  @GetMapping("/google")
  public ResponseEntity<ApiResponse<TokenResponse>> googleLogin(
      @RequestParam String code,
      @RequestParam String redirectUri) {
    TokenResponse token = googleAuthService.googleLogin(code, redirectUri);
    return withRefreshCookie(ApiResponse.ok(token), token);
  }

  @Operation(summary = "모바일 카카오 로그인", description = "카카오 액세스 토큰을 검증해 로그인/가입 처리")
  @PostMapping("/mobile/kakao")
  public ResponseEntity<ApiResponse<TokenResponse>> mobileKakaoLogin(
      @Valid @RequestBody MobileKakaoLoginRequest request, HttpServletRequest httpRequest) {
    String ip = httpRequest.getRemoteAddr();
    if (loginAttemptService.isBlocked(ip)) {
      throw new CustomException(ErrorCode.LOGIN_ATTEMPTS_EXCEEDED);
    }
    try {
      TokenResponse token = kakaoAuthService.kakaoLoginWithToken(request.getAccessToken());
      loginAttemptService.reset(ip);
      return withRefreshCookie(ApiResponse.ok(token), token);
    } catch (CustomException e) {
      loginAttemptService.recordFailure(ip);
      throw e;
    }
  }

  @Operation(summary = "모바일 구글 로그인", description = "구글 idToken을 검증해 로그인/가입 처리")
  @PostMapping("/mobile/google")
  public ResponseEntity<ApiResponse<TokenResponse>> mobileGoogleLogin(
      @Valid @RequestBody MobileGoogleLoginRequest request, HttpServletRequest httpRequest) {
    String ip = httpRequest.getRemoteAddr();
    if (loginAttemptService.isBlocked(ip)) {
      throw new CustomException(ErrorCode.LOGIN_ATTEMPTS_EXCEEDED);
    }
    try {
      TokenResponse token = googleAuthService.googleLoginWithIdToken(request.getIdToken());
      loginAttemptService.reset(ip);
      return withRefreshCookie(ApiResponse.ok(token), token);
    } catch (CustomException e) {
      loginAttemptService.recordFailure(ip);
      throw e;
    }
  }

  @Operation(summary = "로그아웃", description = "Refresh Token 무효화 + 쿠키 제거")
  @PostMapping("/logout")
  public ResponseEntity<ApiResponse<Void>> logout(
      @AuthenticationPrincipal UserDetails userDetails,
      @CookieValue(name = REFRESH_COOKIE, required = false) String cookieToken,
      @RequestHeader(name = "Refresh-Token", required = false) String headerToken) {
    authService.logout(userDetails.getUsername(), pick(cookieToken, headerToken));
    ResponseCookie clear = ResponseCookie.from(REFRESH_COOKIE, "")
        .httpOnly(true)
        .secure(cookieSecure)
        .sameSite("Lax")
        .path(COOKIE_PATH)
        .maxAge(0)
        .build();
    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, clear.toString())
        .body(ApiResponse.ok(null));
  }
}
