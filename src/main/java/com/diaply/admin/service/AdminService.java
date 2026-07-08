package com.diaply.admin.service;

import com.diaply.admin.dto.AdminAiStatsResponse;
import com.diaply.admin.dto.AdminCreditStatsResponse;
import com.diaply.admin.dto.AdminDashboardResponse;
import com.diaply.admin.dto.AdminTestResultDto;
import com.diaply.admin.dto.AdminUserSummary;
import com.diaply.admin.entity.AdminPromptLogEntity;
import com.diaply.report.dto.ReportAdminResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;

public interface AdminService {
  Map<String, String> previewPrompt(String diaryContent, String personaId);
  AdminTestResultDto  runTest(String diaryContent, String personaId);
  Page<AdminPromptLogEntity> getLogs(Pageable pageable);
  AdminAiStatsResponse getAiStats();
  AdminCreditStatsResponse getCreditStats();
  AdminDashboardResponse getDashboardStats();
  Page<AdminUserSummary> getUsers(Pageable pageable);
  Page<AdminUserSummary> searchUsers(String keyword, Pageable pageable);
  Page<ReportAdminResponse> getReports(String status, int page, int size);
  void resolveReport(Long reportId);
}
