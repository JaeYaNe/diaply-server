package com.diaply.report.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ReportRequest(
  @NotBlank
  @Pattern(regexp = "DIARY|COMMENT", message = "targetType은 DIARY 또는 COMMENT여야 합니다.")
  String targetType,

  @NotBlank
  String targetId,

  @NotBlank
  @Pattern(regexp = "SPAM|ABUSE|OBSCENE|PRIVACY|ETC", message = "유효하지 않은 신고 사유입니다.")
  String reasonCd,

  String content
) {}
