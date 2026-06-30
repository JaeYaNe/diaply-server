package com.diaply.admin.service;

import com.diaply.admin.dto.AdminTestResultDto;
import com.diaply.admin.entity.AdminPromptLogEntity;
import com.diaply.admin.repository.AdminPromptLogRepository;
import com.diaply.ai.service.AiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

  private final AiService              aiService;
  private final AdminPromptLogRepository logRepository;

  @Override
  public Map<String, String> previewPrompt(String diaryContent, String personaId) {
    return aiService.previewPrompt(diaryContent, personaId);
  }

  @Override
  @Transactional
  public AdminTestResultDto runTest(String diaryContent, String personaId) {
    long start = System.currentTimeMillis();
    Map<String, String> meta = aiService.generateReviewWithMeta(diaryContent, personaId);
    long elapsed = System.currentTimeMillis() - start;

    AdminPromptLogEntity log = AdminPromptLogEntity.builder()
        .personaId(personaId)
        .diaryContent(diaryContent)
        .systemPrompt(meta.get("systemPrompt"))
        .userMessage(meta.get("userMessage"))
        .llmResult(meta.get("result"))
        .provider(meta.get("provider"))
        .elapsedMs(elapsed)
        .build();
    AdminPromptLogEntity saved = logRepository.save(log);

    return AdminTestResultDto.builder()
        .logId(saved.getLogId())
        .personaId(personaId)
        .diaryContent(diaryContent)
        .systemPrompt(meta.get("systemPrompt"))
        .userMessage(meta.get("userMessage"))
        .llmResult(meta.get("result"))
        .provider(meta.get("provider"))
        .elapsedMs(elapsed)
        .build();
  }

  @Override
  public Page<AdminPromptLogEntity> getLogs(Pageable pageable) {
    return logRepository.findAllByOrderByCreatedAtDesc(pageable);
  }
}
