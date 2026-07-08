package com.diaply.admin.controller;

import com.diaply.ad.entity.AdConfig;
import com.diaply.ad.service.AdConfigService;
import com.diaply.admin.dto.AdminTestRequest;
import com.diaply.admin.dto.AdminTestResultDto;
import com.diaply.admin.entity.AdminPromptLogEntity;
import com.diaply.admin.service.AdminService;
import com.diaply.ai.dto.AiPersonaCreateRequest;
import com.diaply.ai.dto.AiPersonaUpdateRequest;
import com.diaply.ai.dto.AiPromptTemplateUpdateRequest;
import com.diaply.ai.service.AiPersonaService;
import com.diaply.common.dto.ApiResponse;
import com.diaply.report.dto.ReportAdminResponse;
import com.diaply.report.dto.ReportStatusRequest;
import com.diaply.template.dto.VisualTemplateSaveRequest;
import com.diaply.template.service.VisualTemplateService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/api")
@RequiredArgsConstructor
public class AdminApiController {

  private final AdminService          adminService;
  private final AiPersonaService      aiPersonaService;
  private final AdConfigService       adConfigService;
  private final VisualTemplateService visualTemplateService;

  // ─── 인증 체크 ──────────────────────────────────────────────
  private ResponseEntity<?> unauthorized() {
    return ResponseEntity.status(401).body(Map.of("error", "인증 필요"));
  }

  private boolean isLoggedIn(HttpSession session) {
    return Boolean.TRUE.equals(session.getAttribute("adminLoggedIn"));
  }

  // ─── 페르소나 ────────────────────────────────────────────────
  @GetMapping("/personas")
  public ResponseEntity<?> getPersonas(HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    return ResponseEntity.ok(ApiResponse.ok(aiPersonaService.findAllPersonas()));
  }

  @PostMapping("/personas")
  public ResponseEntity<?> createPersona(@RequestBody AiPersonaCreateRequest req, HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    return ResponseEntity.ok(ApiResponse.ok(aiPersonaService.createPersona(req)));
  }

  @PutMapping("/personas/{personaId}")
  public ResponseEntity<?> updatePersona(@PathVariable String personaId,
      @RequestBody AiPersonaUpdateRequest req, HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    return ResponseEntity.ok(ApiResponse.ok(aiPersonaService.updatePersona(personaId, req)));
  }

  @DeleteMapping("/personas/{personaId}")
  public ResponseEntity<?> deletePersona(@PathVariable String personaId, HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    aiPersonaService.deletePersona(personaId);
    return ResponseEntity.ok(ApiResponse.ok(null));
  }

  // ─── 프롬프트 템플릿 ─────────────────────────────────────────
  @GetMapping("/templates")
  public ResponseEntity<?> getTemplates(HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    return ResponseEntity.ok(ApiResponse.ok(aiPersonaService.findAllTemplates()));
  }

  @PutMapping("/templates/{templateId}")
  public ResponseEntity<?> updateTemplate(@PathVariable String templateId,
      @RequestBody AiPromptTemplateUpdateRequest req, HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    return ResponseEntity.ok(ApiResponse.ok(aiPersonaService.updateTemplate(templateId, req)));
  }

  // ─── 테스트 ──────────────────────────────────────────────────
  @PostMapping("/test/preview")
  public ResponseEntity<?> preview(@RequestBody AdminTestRequest req, HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    Map<String, String> result = adminService.previewPrompt(req.getDiaryContent(), req.getPersonaId());
    return ResponseEntity.ok(ApiResponse.ok(result));
  }

  @PostMapping("/test/run")
  public ResponseEntity<?> runTest(@RequestBody AdminTestRequest req, HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    AdminTestResultDto result = adminService.runTest(req.getDiaryContent(), req.getPersonaId());
    return ResponseEntity.ok(ApiResponse.ok(result));
  }

  // ─── 광고 설정 ───────────────────────────────────────────────
  @GetMapping("/ads")
  public ResponseEntity<?> getAds(HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    List<AdConfig> list = adConfigService.findAll();
    return ResponseEntity.ok(ApiResponse.ok(list));
  }

  @PutMapping("/ads/{key}")
  public ResponseEntity<?> updateAd(@PathVariable String key,
      @RequestBody Map<String, String> body, HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    adConfigService.update(key, body.getOrDefault("val", "N"));
    return ResponseEntity.ok(ApiResponse.ok(null));
  }

  // ─── 결과 템플릿 ─────────────────────────────────────────────
  @GetMapping("/visual-templates")
  public ResponseEntity<?> getVisualTemplates(HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    return ResponseEntity.ok(ApiResponse.ok(visualTemplateService.findAll()));
  }

  @PostMapping("/visual-templates")
  public ResponseEntity<?> createVisualTemplate(@RequestBody VisualTemplateSaveRequest req, HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    return ResponseEntity.ok(ApiResponse.ok(visualTemplateService.save(req)));
  }

  @PutMapping("/visual-templates/{key}")
  public ResponseEntity<?> updateVisualTemplate(@PathVariable String key,
      @RequestBody VisualTemplateSaveRequest req, HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    return ResponseEntity.ok(ApiResponse.ok(visualTemplateService.update(key, req)));
  }

  @DeleteMapping("/visual-templates/{key}")
  public ResponseEntity<?> deleteVisualTemplate(@PathVariable String key, HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    visualTemplateService.delete(key);
    return ResponseEntity.ok(ApiResponse.ok(null));
  }

  // ─── 로그 ────────────────────────────────────────────────────
  @GetMapping("/logs")
  public ResponseEntity<?> getLogs(
      @RequestParam(defaultValue = "0")  int page,
      @RequestParam(defaultValue = "20") int size,
      HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    Page<AdminPromptLogEntity> logs = adminService.getLogs(PageRequest.of(page, size));
    return ResponseEntity.ok(ApiResponse.ok(logs));
  }

  // ─── 수익 통계 ───────────────────────────────────────────────
  @GetMapping("/stats/ai")
  public ResponseEntity<?> getAiStats(HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    return ResponseEntity.ok(ApiResponse.ok(adminService.getAiStats()));
  }

  @GetMapping("/credit/stats")
  public ResponseEntity<?> getCreditStats(HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    return ResponseEntity.ok(ApiResponse.ok(adminService.getCreditStats()));
  }

  // ─── 대시보드 통계 ──────────────────────────────────────────
  @GetMapping("/stats/dashboard")
  public ResponseEntity<?> getDashboard(HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    return ResponseEntity.ok(ApiResponse.ok(adminService.getDashboardStats()));
  }

  // ─── 사용자 목록 ─────────────────────────────────────────────
  @GetMapping("/users")
  public ResponseEntity<?> getUsers(
      @RequestParam(defaultValue = "0")  int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(required = false)    String q,
      HttpSession session) {
    if (!isLoggedIn(session)) return unauthorized();
    var pageable = PageRequest.of(page, size);
    var result = (q != null && !q.isBlank())
        ? adminService.searchUsers(q, pageable)
        : adminService.getUsers(pageable);
    return ResponseEntity.ok(ApiResponse.ok(result));
  }

  // ─── 신고 관리 ────────────────────────────────────────────────
  @GetMapping("/reports")
  public ResponseEntity<ApiResponse<Page<ReportAdminResponse>>> getReports(
      @RequestParam(defaultValue = "PENDING") String status,
      @RequestParam(defaultValue = "0")       int page,
      @RequestParam(defaultValue = "20")      int size,
      HttpSession session) {
    if (!isLoggedIn(session)) return ResponseEntity.status(401).body(ApiResponse.ok(null));
    return ResponseEntity.ok(ApiResponse.ok(adminService.getReports(status, page, size)));
  }

  @PatchMapping("/reports/{reportId}/status")
  public ResponseEntity<ApiResponse<Void>> resolveReport(
      @PathVariable Long reportId,
      @RequestBody ReportStatusRequest request,
      HttpSession session) {
    if (!isLoggedIn(session)) return ResponseEntity.status(401).body(ApiResponse.ok(null));
    adminService.resolveReport(reportId);
    return ResponseEntity.ok(ApiResponse.ok(null));
  }
}
