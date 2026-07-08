package com.diaply.report.dto;

import jakarta.validation.constraints.NotBlank;

public record ReportStatusRequest(
  @NotBlank String status
) {}
