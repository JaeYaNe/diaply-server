package com.diaply.credit.controller;

import com.diaply.common.dto.ApiResponse;
import com.diaply.credit.dto.CreditBalanceResponse;
import com.diaply.credit.service.CreditService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/credit")
@RequiredArgsConstructor
public class CreditController {

  private final CreditService creditService;

  @GetMapping("/balance")
  public ResponseEntity<ApiResponse<CreditBalanceResponse>> getBalance(
      @AuthenticationPrincipal UserDetails userDetails) {
    return ResponseEntity.ok(ApiResponse.ok(
        creditService.getBalance(userDetails.getUsername())));
  }
}
