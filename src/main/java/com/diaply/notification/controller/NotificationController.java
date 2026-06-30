package com.diaply.notification.controller;

import com.diaply.common.dto.ApiResponse;
import com.diaply.notification.dto.NotificationResponse;
import com.diaply.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "알림", description = "읽음/미읽음 알림 관리")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

  private final NotificationService notificationService;

  @Operation(summary = "내 알림 목록")
  @GetMapping
  public ResponseEntity<ApiResponse<List<NotificationResponse>>> getMyNotifications(
      @AuthenticationPrincipal UserDetails userDetails) {
    return ResponseEntity.ok(
        ApiResponse.ok(notificationService.getMyNotifications(userDetails.getUsername())));
  }

  @Operation(summary = "미읽음 알림 수")
  @GetMapping("/unread-count")
  public ResponseEntity<ApiResponse<Map<String, Long>>> countUnread(
      @AuthenticationPrincipal UserDetails userDetails) {
    long count = notificationService.countUnread(userDetails.getUsername());
    return ResponseEntity.ok(ApiResponse.ok(Map.of("count", count)));
  }

  @Operation(summary = "단건 읽음 처리")
  @PatchMapping("/{notificationId}/read")
  public ResponseEntity<ApiResponse<Void>> markAsRead(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String notificationId) {
    notificationService.markAsRead(userDetails.getUsername(), notificationId);
    return ResponseEntity.ok(ApiResponse.ok(null));
  }

  @Operation(summary = "전체 읽음 처리")
  @PatchMapping("/read-all")
  public ResponseEntity<ApiResponse<Void>> markAllAsRead(
      @AuthenticationPrincipal UserDetails userDetails) {
    notificationService.markAllAsRead(userDetails.getUsername());
    return ResponseEntity.ok(ApiResponse.ok(null));
  }

  @Operation(summary = "그룹 콕 찌르기 - 오늘 미작성 멤버에게 알림")
  @PostMapping("/poke/group/{groupId}")
  public ResponseEntity<ApiResponse<Void>> pokeGroup(
      @AuthenticationPrincipal UserDetails userDetails,
      @PathVariable String groupId) {
    notificationService.pokeGroup(userDetails.getUsername(), groupId);
    return ResponseEntity.ok(ApiResponse.ok(null));
  }
}
