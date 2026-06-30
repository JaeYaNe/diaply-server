package com.diaply.member.controller;

import com.diaply.common.dto.ApiResponse;
import com.diaply.member.dto.MemberResponse;
import com.diaply.member.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "회원", description = "프로필 조회 및 수정")
@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

  private final MemberService memberService;

  @Operation(summary = "내 프로필 조회")
  @GetMapping("/me")
  public ResponseEntity<ApiResponse<MemberResponse>> getMyProfile(
      @AuthenticationPrincipal UserDetails userDetails) {
    return ResponseEntity.ok(ApiResponse.ok(memberService.getMyProfile(userDetails.getUsername())));
  }

  @Operation(summary = "닉네임 변경")
  @PatchMapping("/me/nickname")
  public ResponseEntity<ApiResponse<MemberResponse>> updateNickname(
      @AuthenticationPrincipal UserDetails userDetails,
      @RequestParam String nickNm) {
    return ResponseEntity.ok(
        ApiResponse.ok(memberService.updateNickname(userDetails.getUsername(), nickNm)));
  }

  @Operation(summary = "비밀번호 변경")
  @PatchMapping("/me/password")
  public ResponseEntity<ApiResponse<MemberResponse>> updatePassword(
      @AuthenticationPrincipal UserDetails userDetails,
      @RequestParam String currentPw,
      @RequestParam String newPw) {
    return ResponseEntity.ok(
        ApiResponse.ok(memberService.updatePassword(userDetails.getUsername(), currentPw, newPw)));
  }

  @Operation(summary = "프로필 이미지 변경")
  @PatchMapping("/me/profile-image")
  public ResponseEntity<ApiResponse<MemberResponse>> updateProfileImage(
      @AuthenticationPrincipal UserDetails userDetails,
      @RequestParam MultipartFile image) {
    return ResponseEntity.ok(
        ApiResponse.ok(memberService.updateProfileImage(userDetails.getUsername(), image)));
  }

  @Operation(summary = "프로필 아이콘(이모지) 변경")
  @PatchMapping("/me/profile-icon")
  public ResponseEntity<ApiResponse<MemberResponse>> updateProfileIcon(
      @AuthenticationPrincipal UserDetails userDetails,
      @RequestParam String profileIcon) {
    return ResponseEntity.ok(
        ApiResponse.ok(memberService.updateProfileIcon(userDetails.getUsername(), profileIcon)));
  }

  @Operation(summary = "회원 탈퇴")
  @DeleteMapping("/me")
  public ResponseEntity<ApiResponse<Void>> withdraw(
      @AuthenticationPrincipal UserDetails userDetails) {
    memberService.withdraw(userDetails.getUsername());
    return ResponseEntity.ok(ApiResponse.ok(null));
  }
}
