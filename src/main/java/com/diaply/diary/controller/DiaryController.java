package com.diaply.diary.controller;

import com.diaply.common.dto.ApiResponse;
import com.diaply.common.dto.PageResponse;
import com.diaply.diary.dto.AiUsageResponse;
import com.diaply.diary.dto.DiaryRequest;
import com.diaply.diary.dto.DiaryResponse;
import com.diaply.diary.service.DiaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "일기", description = "하루 기록 CRUD + AI 총평")
@RestController
@RequestMapping("/api/diaries")
@RequiredArgsConstructor
@Validated
public class DiaryController {

  private final DiaryService diaryService;

  @Operation(summary = "일기 작성")
  @PostMapping
  public ResponseEntity<ApiResponse<DiaryResponse>> createDiary(
      @AuthenticationPrincipal UserDetails userDetails,
      @Valid @RequestBody DiaryRequest request) {
    return ResponseEntity.ok(
        ApiResponse.ok(diaryService.createDiary(userDetails.getUsername(), request)));
  }

  @Operation(summary = "내 일기 목록")
  @GetMapping
  public ResponseEntity<ApiResponse<List<DiaryResponse>>> getMyDiaries(
      @AuthenticationPrincipal UserDetails userDetails) {
    return ResponseEntity.ok(ApiResponse.ok(diaryService.getMyDiaries(userDetails.getUsername())));
  }

  @Operation(summary = "일기 상세")
  @GetMapping("/{diaryId}")
  public ResponseEntity<ApiResponse<DiaryResponse>> getDiary(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String diaryId) {
    return ResponseEntity.ok(
        ApiResponse.ok(diaryService.getDiary(userDetails.getUsername(), diaryId)));
  }

  @Operation(summary = "그룹 피드 (페이지네이션)")
  @GetMapping("/group/{groupId}")
  public ResponseEntity<ApiResponse<PageResponse<DiaryResponse>>> getGroupFeed(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String groupId,
      @RequestParam(defaultValue = "0") @Min(value = 0, message = "page는 0 이상이어야 합니다.") int page,
      @RequestParam(defaultValue = "10") @Min(value = 1, message = "size는 1 이상이어야 합니다.") @Max(value = 100, message = "size는 100 이하이어야 합니다.") int size) {
    return ResponseEntity.ok(
        ApiResponse.ok(diaryService.getGroupFeed(userDetails.getUsername(), groupId, page, size)));
  }

  @Operation(summary = "개인 캘린더 조회")
  @GetMapping("/calendar")
  public ResponseEntity<ApiResponse<List<DiaryResponse>>> getCalendar(
      @AuthenticationPrincipal UserDetails userDetails,
      @RequestParam int year,
      @RequestParam int month) {
    return ResponseEntity.ok(
        ApiResponse.ok(diaryService.getCalendar(userDetails.getUsername(), year, month)));
  }

  @Operation(summary = "그룹 캘린더 조회")
  @GetMapping("/calendar/group/{groupId}")
  public ResponseEntity<ApiResponse<List<DiaryResponse>>> getGroupCalendar(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String groupId,
      @RequestParam int year,
      @RequestParam int month) {
    return ResponseEntity.ok(
        ApiResponse.ok(diaryService.getGroupCalendar(userDetails.getUsername(), groupId, year, month)));
  }

  @Operation(summary = "오늘 그룹 일기 작성 여부")
  @GetMapping("/today/group/{groupId}")
  public ResponseEntity<ApiResponse<Boolean>> hasTodayGroupDiary(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String groupId) {
    return ResponseEntity.ok(
        ApiResponse.ok(diaryService.hasTodayGroupDiary(userDetails.getUsername(), groupId)));
  }

  @Operation(summary = "일기 수정")
  @PutMapping("/{diaryId}")
  public ResponseEntity<ApiResponse<DiaryResponse>> updateDiary(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String diaryId,
      @Valid @RequestBody DiaryRequest request) {
    return ResponseEntity.ok(
        ApiResponse.ok(diaryService.updateDiary(userDetails.getUsername(), diaryId, request)));
  }

  @Operation(summary = "일기 삭제")
  @DeleteMapping("/{diaryId}")
  public ResponseEntity<ApiResponse<Void>> deleteDiary(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String diaryId) {
    diaryService.deleteDiary(userDetails.getUsername(), diaryId);
    return ResponseEntity.ok(ApiResponse.ok(null));
  }

  @Operation(summary = "오늘 AI 총평 사용량")
  @GetMapping("/ai-usage")
  public ResponseEntity<ApiResponse<AiUsageResponse>> getAiUsage(
      @AuthenticationPrincipal UserDetails userDetails) {
    return ResponseEntity.ok(ApiResponse.ok(diaryService.getAiUsage(userDetails.getUsername())));
  }

  @Operation(summary = "공개범위 변경")
  @PatchMapping("/{diaryId}/visibility")
  public ResponseEntity<ApiResponse<Void>> updateVisibility(
      @PathVariable String diaryId,
      @RequestBody Map<String, String> body,
      @AuthenticationPrincipal UserDetails userDetails) {
    diaryService.updateVisibility(diaryId, userDetails.getUsername(), body.get("groupId"));
    return ResponseEntity.ok(ApiResponse.ok(null));
  }

  @Operation(summary = "AI 총평 생성 (비동기)",
      description = "personaId: DB의 tb_ai_persona.persona_id 값 (OFFICIAL/HISTORICAL/BUTLER/SPICY 등). 즉시 PENDING 상태를 반환하고 백그라운드에서 생성.")
  @PostMapping("/{diaryId}/ai-result")
  public ResponseEntity<ApiResponse<DiaryResponse>> generateAiResult(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String diaryId,
      @RequestParam(defaultValue = "OFFICIAL") String personaId) {
    return ResponseEntity.ok(
        ApiResponse.ok(diaryService.generateAiResult(userDetails.getUsername(), diaryId, personaId)));
  }

  @Operation(summary = "AI 총평 상태 조회", description = "status: PENDING/DONE/FAILED/null")
  @GetMapping("/{diaryId}/ai/status")
  public ResponseEntity<ApiResponse<Map<String, Object>>> getAiStatus(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String diaryId) {
    DiaryResponse diary = diaryService.getDiary(userDetails.getUsername(), diaryId);
    Map<String, Object> data = new HashMap<>();
    data.put("status", diary.getAiStatus());
    data.put("aiResult", diary.getAiResult());
    return ResponseEntity.ok(ApiResponse.ok(data));
  }
}
