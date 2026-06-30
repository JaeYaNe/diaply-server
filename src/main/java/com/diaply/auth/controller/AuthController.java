package com.diaply.auth.controller;

import com.diaply.auth.dto.LoginRequest;
import com.diaply.auth.dto.SignupRequest;
import com.diaply.auth.dto.TokenResponse;
import com.diaply.auth.service.AuthService;
import com.diaply.auth.service.GoogleAuthService;
import com.diaply.auth.service.KakaoAuthService;
import com.diaply.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Tag(name = "인증", description = "회원가입 / 로그인 / 토큰 갱신")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthService authService;
  private final KakaoAuthService kakaoAuthService;
  private final GoogleAuthService googleAuthService;

  @Operation(summary = "회원가입")
  @PostMapping("/signup")
  public ResponseEntity<ApiResponse<TokenResponse>> signup(@Valid @RequestBody SignupRequest request) {
    return ResponseEntity.ok(ApiResponse.ok("회원가입 완료", authService.signup(request)));
  }

  @Operation(summary = "로그인")
  @PostMapping("/login")
  public ResponseEntity<ApiResponse<TokenResponse>> login(@Valid @RequestBody LoginRequest request) {
    return ResponseEntity.ok(ApiResponse.ok(authService.login(request)));
  }

  @Operation(summary = "토큰 갱신")
  @PostMapping("/refresh")
  public ResponseEntity<ApiResponse<TokenResponse>> refresh(
      @RequestHeader("Refresh-Token") String refreshToken) {
    return ResponseEntity.ok(ApiResponse.ok(authService.refresh(refreshToken)));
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
    return ResponseEntity.ok(ApiResponse.ok(kakaoAuthService.kakaoLogin(code, redirectUri)));
  }

  @Operation(summary = "구글 로그인")
  @GetMapping("/google")
  public ResponseEntity<ApiResponse<TokenResponse>> googleLogin(
      @RequestParam String code,
      @RequestParam String redirectUri) {
    return ResponseEntity.ok(ApiResponse.ok(googleAuthService.googleLogin(code, redirectUri)));
  }

  @Operation(summary = "로그아웃", description = "Refresh Token 무효화")
  @PostMapping("/logout")
  public ResponseEntity<ApiResponse<Void>> logout(
      @AuthenticationPrincipal UserDetails userDetails) {
    authService.logout(userDetails.getUsername());
    return ResponseEntity.ok(ApiResponse.ok(null));
  }
}
