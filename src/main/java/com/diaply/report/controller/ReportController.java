package com.diaply.report.controller;

import com.diaply.common.dto.ApiResponse;
import com.diaply.report.dto.ReportRequest;
import com.diaply.report.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

  private final ReportService reportService;

  @PostMapping
  public ResponseEntity<ApiResponse<Void>> createReport(
      @AuthenticationPrincipal UserDetails userDetails,
      @Valid @RequestBody ReportRequest request) {
    reportService.create(userDetails.getUsername(), request);
    return ResponseEntity.ok(ApiResponse.ok(null));
  }
}
