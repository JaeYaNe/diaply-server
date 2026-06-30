package com.diaply.ai.controller;

import com.diaply.ai.dto.*;
import com.diaply.ai.service.AiPersonaService;
import com.diaply.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "AI 페르소나", description = "페르소나 목록 조회 및 관리")
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiPersonaController {

  private final AiPersonaService aiPersonaService;

  @Operation(summary = "페르소나 목록 조회")
  @GetMapping("/personas")
  public ResponseEntity<ApiResponse<List<AiPersonaResponse>>> getPersonas() {
    return ResponseEntity.ok(ApiResponse.ok(aiPersonaService.findAllPersonas()));
  }

  @Operation(summary = "페르소나 수정")
  @PutMapping("/personas/{personaId}")
  public ResponseEntity<ApiResponse<AiPersonaResponse>> updatePersona(
      @PathVariable String personaId,
      @RequestBody AiPersonaUpdateRequest request) {
    return ResponseEntity.ok(ApiResponse.ok(aiPersonaService.updatePersona(personaId, request)));
  }

  @Operation(summary = "프롬프트 템플릿 목록 조회")
  @GetMapping("/prompt-templates")
  public ResponseEntity<ApiResponse<List<AiPromptTemplateResponse>>> getTemplates() {
    return ResponseEntity.ok(ApiResponse.ok(aiPersonaService.findAllTemplates()));
  }

  @Operation(summary = "프롬프트 템플릿 수정")
  @PutMapping("/prompt-templates/{templateId}")
  public ResponseEntity<ApiResponse<AiPromptTemplateResponse>> updateTemplate(
      @PathVariable String templateId,
      @RequestBody AiPromptTemplateUpdateRequest request) {
    return ResponseEntity.ok(ApiResponse.ok(aiPersonaService.updateTemplate(templateId, request)));
  }
}
