package com.diaply.group.controller;

import com.diaply.auth.service.LoginAttemptService;
import com.diaply.common.dto.ApiResponse;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.group.dto.GroupMemberResponse;
import com.diaply.group.dto.GroupPreviewResponse;
import com.diaply.group.dto.GroupRequest;
import com.diaply.group.dto.GroupResponse;
import com.diaply.group.service.GroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.function.Supplier;

@Tag(name = "그룹", description = "그룹 생성/참가/조회")
@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

  private final GroupService groupService;
  private final LoginAttemptService loginAttemptService;

  // 초대 코드는 6자리 숫자라 대입하면 맞힌다. 틀린 코드만 IP 별로 센다.
  // 성공해도 초기화하지 않는다: 자기 그룹 코드를 섞어 넣어 카운트를 지우는 우회를 막는다.
  private <T> T limitCodeGuess(HttpServletRequest request, Supplier<T> action) {
    String key = "join:" + request.getRemoteAddr();
    if (loginAttemptService.isBlocked(key)) {
      throw new CustomException(ErrorCode.LOGIN_ATTEMPTS_EXCEEDED);
    }
    try {
      return action.get();
    } catch (CustomException e) {
      if (e.getCode().equals(ErrorCode.INVALID_INVITE_CODE.getCode())) {
        loginAttemptService.recordFailure(key);
      }
      throw e;
    }
  }

  @Operation(summary = "그룹 미리보기 (인증 불필요)")
  @GetMapping("/preview")
  public ResponseEntity<ApiResponse<GroupPreviewResponse>> preview(
      @RequestParam String joinCode, HttpServletRequest request) {
    return ResponseEntity.ok(ApiResponse.ok(
        limitCodeGuess(request, () -> groupService.previewByCode(joinCode))));
  }

  @Operation(summary = "그룹 생성")
  @PostMapping
  public ResponseEntity<ApiResponse<GroupResponse>> createGroup(
      @AuthenticationPrincipal UserDetails userDetails,
      @Valid @RequestBody GroupRequest request) {
    return ResponseEntity.ok(
        ApiResponse.ok(groupService.createGroup(userDetails.getUsername(), request)));
  }

  @Operation(summary = "입장코드로 그룹 참가")
  @PostMapping("/join")
  public ResponseEntity<ApiResponse<GroupResponse>> joinGroup(
      @AuthenticationPrincipal UserDetails userDetails,
      @RequestParam String joinCode, HttpServletRequest request) {
    return ResponseEntity.ok(ApiResponse.ok(
        limitCodeGuess(request, () -> groupService.joinGroup(userDetails.getUsername(), joinCode))));
  }

  @Operation(summary = "입장코드 재발급")
  @PostMapping("/{groupId}/join-code")
  public ResponseEntity<ApiResponse<String>> regenerateJoinCode(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String groupId) {
    return ResponseEntity.ok(
        ApiResponse.ok(groupService.regenerateJoinCode(userDetails.getUsername(), groupId)));
  }

  @Operation(summary = "내 그룹 목록")
  @GetMapping
  public ResponseEntity<ApiResponse<List<GroupResponse>>> getMyGroups(
      @AuthenticationPrincipal UserDetails userDetails) {
    return ResponseEntity.ok(ApiResponse.ok(groupService.getMyGroups(userDetails.getUsername())));
  }

  @Operation(summary = "그룹 상세")
  @GetMapping("/{groupId}")
  public ResponseEntity<ApiResponse<GroupResponse>> getGroup(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String groupId) {
    return ResponseEntity.ok(
        ApiResponse.ok(groupService.getGroup(userDetails.getUsername(), groupId)));
  }

  @Operation(summary = "그룹 멤버 목록 (오늘 작성 여부 포함)")
  @GetMapping("/{groupId}/members")
  public ResponseEntity<ApiResponse<List<GroupMemberResponse>>> getGroupMembers(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String groupId) {
    return ResponseEntity.ok(
        ApiResponse.ok(groupService.getGroupMembers(userDetails.getUsername(), groupId)));
  }

  @Operation(summary = "그룹 아이콘(이모지) 변경 — ADMIN+")
  @PatchMapping("/{groupId}/icon")
  public ResponseEntity<ApiResponse<GroupResponse>> updateGroupIcon(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String groupId,
      @RequestParam String icon) {
    return ResponseEntity.ok(
        ApiResponse.ok(groupService.updateGroupIcon(userDetails.getUsername(), groupId, icon)));
  }

  @Operation(summary = "그룹 이미지 변경 — ADMIN+")
  @PatchMapping("/{groupId}/image")
  public ResponseEntity<ApiResponse<GroupResponse>> updateGroupImage(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String groupId,
      @RequestParam MultipartFile image) {
    return ResponseEntity.ok(
        ApiResponse.ok(groupService.updateGroupImage(userDetails.getUsername(), groupId, image)));
  }

  @Operation(summary = "그룹 이름 변경 — ADMIN+")
  @PatchMapping("/{groupId}/name")
  public ResponseEntity<ApiResponse<GroupResponse>> updateGroupName(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String groupId,
      @RequestParam String name) {
    return ResponseEntity.ok(
        ApiResponse.ok(groupService.updateGroupName(userDetails.getUsername(), groupId, name)));
  }

  @Operation(summary = "멤버 추방 — ADMIN+")
  @DeleteMapping("/{groupId}/members/{targetUserId}")
  public ResponseEntity<ApiResponse<Void>> kickMember(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String groupId,
      @PathVariable String targetUserId) {
    groupService.kickMember(userDetails.getUsername(), groupId, targetUserId);
    return ResponseEntity.ok(ApiResponse.ok(null));
  }

  @Operation(summary = "멤버 역할 변경 — OWNER")
  @PatchMapping("/{groupId}/members/{targetUserId}/role")
  public ResponseEntity<ApiResponse<Void>> updateMemberRole(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String groupId,
      @PathVariable String targetUserId,
      @RequestParam String role) {
    groupService.updateMemberRole(userDetails.getUsername(), groupId, targetUserId, role);
    return ResponseEntity.ok(ApiResponse.ok(null));
  }

  @Operation(summary = "그룹 탈퇴 — ADMIN/MEMBER")
  @DeleteMapping("/{groupId}/leave")
  public ResponseEntity<ApiResponse<Void>> leaveGroup(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String groupId) {
    groupService.leaveGroup(userDetails.getUsername(), groupId);
    return ResponseEntity.ok(ApiResponse.ok(null));
  }

  @Operation(summary = "그룹 삭제 — OWNER")
  @DeleteMapping("/{groupId}")
  public ResponseEntity<ApiResponse<Void>> deleteGroup(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String groupId) {
    groupService.deleteGroup(userDetails.getUsername(), groupId);
    return ResponseEntity.ok(ApiResponse.ok(null));
  }
}
