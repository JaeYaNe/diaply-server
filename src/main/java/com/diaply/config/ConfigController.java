package com.diaply.config;

import com.diaply.ad.service.AdConfigService;
import com.diaply.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
public class ConfigController {

  private final AdConfigService adConfigService;

  @GetMapping("/ads")
  public ResponseEntity<ApiResponse<Map<String, Boolean>>> getAdConfig() {
    return ResponseEntity.ok(ApiResponse.ok(adConfigService.getEnabledMap()));
  }
}
