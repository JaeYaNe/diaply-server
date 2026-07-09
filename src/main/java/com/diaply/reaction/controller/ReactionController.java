package com.diaply.reaction.controller;

import com.diaply.common.dto.ApiResponse;
import com.diaply.reaction.dto.ReactionRequest;
import com.diaply.reaction.dto.ReactionSummary;
import com.diaply.reaction.service.ReactionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "이모지 반응", description = "일기 이모지 반응")
@RestController
@RequestMapping("/api/diaries/{diaryId}/reactions")
@RequiredArgsConstructor
public class ReactionController {

  private final ReactionService reactionService;

  @GetMapping
  public ResponseEntity<ApiResponse<List<ReactionSummary>>> get(
      @PathVariable String diaryId,
      @AuthenticationPrincipal UserDetails u) {
    return ResponseEntity.ok(ApiResponse.ok(reactionService.getReactions(diaryId, u.getUsername())));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<List<ReactionSummary>>> toggle(
      @PathVariable String diaryId,
      @Valid @RequestBody ReactionRequest request,
      @AuthenticationPrincipal UserDetails u) {
    return ResponseEntity.ok(ApiResponse.ok(reactionService.toggle(diaryId, u.getUsername(), request.getEmoji())));
  }
}
