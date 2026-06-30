package com.diaply.admin.service;

import com.diaply.admin.dto.AdminTestResultDto;
import com.diaply.admin.entity.AdminPromptLogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;

public interface AdminService {
  Map<String, String> previewPrompt(String diaryContent, String personaId);
  AdminTestResultDto  runTest(String diaryContent, String personaId);
  Page<AdminPromptLogEntity> getLogs(Pageable pageable);
}
