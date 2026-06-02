package com.reday.auth.controller;

import com.reday.auth.dto.LoginRequest;
import com.reday.auth.dto.SignupRequest;
import com.reday.auth.dto.TokenResponse;
import com.reday.auth.service.AuthService;
import com.reday.common.dto.ApiResponse;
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

  @Operation(summary = "로그아웃", description = "Refresh Token 무효화")
  @PostMapping("/logout")
  public ResponseEntity<ApiResponse<Void>> logout(
      @AuthenticationPrincipal UserDetails userDetails) {
    authService.logout(userDetails.getUsername());
    return ResponseEntity.ok(ApiResponse.ok(null));
  }
}
