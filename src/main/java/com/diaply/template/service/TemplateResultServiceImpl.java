package com.diaply.template.service;

import com.diaply.ai.service.AiService;
import com.diaply.common.util.IdGenerator;
import com.diaply.template.entity.TemplateResultEntity;
import com.diaply.template.repository.TemplateResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TemplateResultServiceImpl implements TemplateResultService {

  private final TemplateResultRepository templateResultRepository;
  private final AiService aiService;

  @Override
  public String getOrGenerate(String diaryContent, String diaryId, String tmplKey) {
    return templateResultRepository.findByDiaryIdAndTmplKey(diaryId, tmplKey)
        .map(TemplateResultEntity::getResultContent)
        .orElseGet(() -> generateAndSave(diaryContent, diaryId, tmplKey));
  }

  private String generateAndSave(String diaryContent, String diaryId, String tmplKey) {
    String result = aiService.generateTemplateChunk(diaryContent, tmplKey);
    try {
      templateResultRepository.save(TemplateResultEntity.builder()
          .resultId(IdGenerator.generate())
          .diaryId(diaryId)
          .tmplKey(tmplKey)
          .resultContent(result)
          .build());
    } catch (DataIntegrityViolationException ignored) {
      // 동시 요청으로 unique 위반 시 생성된 결과 그대로 반환
    }
    return result;
  }

  @Override
  @Transactional
  public void evictByDiaryId(String diaryId) {
    templateResultRepository.deleteByDiaryId(diaryId);
  }
}
