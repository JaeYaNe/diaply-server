package com.diaply.template.controller;

import com.diaply.common.dto.ApiResponse;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.diary.entity.Diary;
import com.diaply.diary.repository.DiaryRepository;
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
  private final DiaryRepository        diaryRepository;

  @GetMapping("/api/visual-templates")
  public ResponseEntity<ApiResponse<List<VisualTemplateDto>>> getActive() {
    return ResponseEntity.ok(ApiResponse.ok(visualTemplateService.findActive()));
  }

  @PostMapping("/api/visual-templates/chunk")
  public ResponseEntity<ApiResponse<String>> chunk(
      @AuthenticationPrincipal UserDetails user,
      @RequestBody ChunkRequest req
  ) {
    Diary diary = diaryRepository.findById(req.diaryId())
        .orElseThrow(() -> new CustomException(ErrorCode.DIARY_NOT_FOUND));

    if (diary.getContent() == null || diary.getContent().isBlank()) {
      return ResponseEntity.ok(ApiResponse.ok("{}"));
    }

    String result = templateResultService.getOrGenerate(diary.getContent(), req.diaryId(), req.tmplKey());
    return ResponseEntity.ok(ApiResponse.ok(result));
  }

  record ChunkRequest(@NotBlank String diaryId, @NotBlank String tmplKey) {}
}
