package com.diaply.report.dto;

import com.diaply.report.entity.ReportEntity;

import java.time.LocalDateTime;

public record ReportAdminResponse(
  Long reportId,
  String reporterId,
  String targetType,
  String targetId,
  String reasonCd,
  String content,
  String targetOwnerId,
  String targetSnapshot,
  String status,
  LocalDateTime registerDate
) {
  public static ReportAdminResponse from(ReportEntity e) {
    return new ReportAdminResponse(
      e.getReportId(), e.getReporterId(), e.getTargetType(), e.getTargetId(),
      e.getReasonCd(), e.getContent(), e.getTargetOwnerId(), e.getTargetSnapshot(),
      e.getStatus(), e.getRegisterDate()
    );
  }
}
