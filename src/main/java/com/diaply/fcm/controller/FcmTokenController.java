package com.diaply.fcm.controller;

import com.diaply.common.dto.ApiResponse;
import com.diaply.fcm.dto.FcmTokenRequest;
import com.diaply.fcm.service.FcmService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fcm")
@RequiredArgsConstructor
public class FcmTokenController {

  private final FcmService fcmService;

  @PostMapping("/token")
  public ResponseEntity<ApiResponse<Void>> register(
      @AuthenticationPrincipal UserDetails user,
      @Valid @RequestBody FcmTokenRequest req
  ) {
    fcmService.registerToken(user.getUsername(), req.token());
    return ResponseEntity.ok(ApiResponse.ok(null));
  }

  @DeleteMapping("/token")
  public ResponseEntity<ApiResponse<Void>> delete(
      @Valid @RequestBody FcmTokenRequest req
  ) {
    fcmService.deleteToken(req.token());
    return ResponseEntity.ok(ApiResponse.ok(null));
  }
}
