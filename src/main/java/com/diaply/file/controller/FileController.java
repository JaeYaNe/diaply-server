package com.diaply.file.controller;

import com.diaply.common.dto.ApiResponse;
import com.diaply.file.dto.FileResponse;
import com.diaply.file.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "파일", description = "이미지 업로드")
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

  private final FileService fileService;

  @Operation(summary = "일기 이미지 업로드", description = "jpeg/png/webp, 최대 5MB. 클라이언트 사전 압축 권장 (1280px / 500KB).")
  @PostMapping(value = "/diary-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<ApiResponse<FileResponse>> uploadDiaryImage(
      @AuthenticationPrincipal UserDetails userDetails,
      @RequestPart("file") MultipartFile file,
      @RequestParam(required = false) String fileGrpId) {
    return ResponseEntity.ok(
        ApiResponse.ok(fileService.uploadDiaryImage(userDetails.getUsername(), file, fileGrpId)));
  }
}
