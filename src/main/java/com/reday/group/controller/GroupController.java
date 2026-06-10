package com.reday.group.controller;

import com.reday.common.dto.ApiResponse;
import com.reday.group.dto.GroupMemberResponse;
import com.reday.group.dto.GroupRequest;
import com.reday.group.dto.GroupResponse;
import com.reday.group.service.GroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "그룹", description = "그룹 생성/참가/조회")
@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

  private final GroupService groupService;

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
      @RequestParam String joinCode) {
    return ResponseEntity.ok(
        ApiResponse.ok(groupService.joinGroup(userDetails.getUsername(), joinCode)));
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
}
