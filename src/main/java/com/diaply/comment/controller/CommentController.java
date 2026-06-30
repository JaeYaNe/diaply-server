package com.diaply.comment.controller;

import com.diaply.comment.dto.CommentRequest;
import com.diaply.comment.dto.CommentResponse;
import com.diaply.comment.service.CommentService;
import com.diaply.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "댓글", description = "친구 댓글 CRUD")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommentController {

  private final CommentService commentService;

  @Operation(summary = "댓글 작성")
  @PostMapping("/diaries/{diaryId}/comments")
  public ResponseEntity<ApiResponse<CommentResponse>> addComment(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String diaryId,
      @Valid @RequestBody CommentRequest request) {
    return ResponseEntity.ok(
        ApiResponse.ok(commentService.addComment(userDetails.getUsername(), diaryId, request)));
  }

  @Operation(summary = "댓글 목록 조회")
  @GetMapping("/diaries/{diaryId}/comments")
  public ResponseEntity<ApiResponse<List<CommentResponse>>> getComments(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String diaryId) {
    return ResponseEntity.ok(
        ApiResponse.ok(commentService.getComments(userDetails.getUsername(), diaryId)));
  }

  @Operation(summary = "댓글 수정")
  @PutMapping("/comments/{commentId}")
  public ResponseEntity<ApiResponse<CommentResponse>> updateComment(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String commentId,
      @Valid @RequestBody CommentRequest request) {
    return ResponseEntity.ok(
        ApiResponse.ok(commentService.updateComment(userDetails.getUsername(), commentId, request)));
  }

  @Operation(summary = "댓글 삭제")
  @DeleteMapping("/comments/{commentId}")
  public ResponseEntity<ApiResponse<Void>> deleteComment(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String commentId) {
    commentService.deleteComment(userDetails.getUsername(), commentId);
    return ResponseEntity.ok(ApiResponse.ok(null));
  }
}
