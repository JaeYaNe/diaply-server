package com.diaply.template.controller;

import com.diaply.common.dto.ApiResponse;
import com.diaply.diary.service.DiaryService;
import com.diaply.template.dto.VisualTemplateDto;
import com.diaply.template.service.TemplateResultService;
import com.diaply.template.service.VisualTemplateService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class VisualTemplateController {

  private final VisualTemplateService  visualTemplateService;
  private final TemplateResultService  templateResultService;
  private final DiaryService           diaryService;

  @GetMapping("/api/visual-templates")
  public ResponseEntity<ApiResponse<List<VisualTemplateDto>>> getActive() {
    return ResponseEntity.ok(ApiResponse.ok(visualTemplateService.findActive()));
  }

  @PostMapping("/api/visual-templates/chunk")
  public ResponseEntity<ApiResponse<String>> chunk(
      @AuthenticationPrincipal UserDetails user,
      @RequestBody ChunkRequest req
  ) {
    // 예전에는 DiaryRepository 를 직접 읽어 접근 검사가 전혀 없었다. 로그인만 하면 임의의
    // diaryId 로 남의 비공개 일기 본문을 AI 가공 결과로 받아 갈 수 있었다.
    String content = diaryService.getReadableContent(user.getUsername(), req.diaryId());

    if (content == null || content.isBlank()) {
      return ResponseEntity.ok(ApiResponse.ok("{}"));
    }

    String result = templateResultService.getOrGenerate(
        user.getUsername(), content, req.diaryId(), req.tmplKey());
    return ResponseEntity.ok(ApiResponse.ok(result));
  }

  record ChunkRequest(@NotBlank String diaryId, @NotBlank String tmplKey) {}
}
