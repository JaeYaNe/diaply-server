package com.diaply.template.service;

import com.diaply.ad.service.AdConfigService;
import com.diaply.ai.service.AiCallLogService;
import com.diaply.ai.service.AiService;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.common.util.IdGenerator;
import com.diaply.template.entity.TemplateResultEntity;
import com.diaply.template.repository.TemplateResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TemplateResultServiceImpl implements TemplateResultService {

  private static final int DEFAULT_CHUNK_DAILY_LIMIT = 30;

  private final TemplateResultRepository templateResultRepository;
  private final AiService aiService;
  private final AiCallLogService aiCallLogService;
  private final AdConfigService adConfigService;

  @Override
  public String getOrGenerate(String userId, String diaryContent, String diaryId, String tmplKey) {
    return templateResultRepository.findByDiaryIdAndTmplKey(diaryId, tmplKey)
        .map(TemplateResultEntity::getResultContent)
        .orElseGet(() -> generateAndSave(userId, diaryContent, diaryId, tmplKey));
  }

  /**
   * 캐시가 비어 실제 호출이 나가는 지점. 한도는 여기서만 소모된다 — 캐시 적중은 비용이 아니다.
   * 일기를 수정하면 캐시가 evict 되므로, 한도가 없으면 수정 반복만으로 무제한 호출이 가능했다.
   */
  private String generateAndSave(String userId, String diaryContent, String diaryId, String tmplKey) {
    String callId = aiCallLogService.reserve(userId, diaryId, AiCallLogService.CALL_TYPE_CHUNK, tmplKey);
    if (aiCallLogService.countTodayUsage(userId, AiCallLogService.CALL_TYPE_CHUNK) > getChunkDailyLimit()) {
      aiCallLogService.cancel(callId);
      throw new CustomException(ErrorCode.AI_CHUNK_DAILY_LIMIT_EXCEEDED);
    }

    long startedAt = System.currentTimeMillis();
    String result;
    try {
      result = aiService.generateTemplateChunk(diaryContent, tmplKey);
      aiCallLogService.markDone(callId, "deepseek", aiService.activeModel(), System.currentTimeMillis() - startedAt);
    } catch (Exception e) {
      String errorCode = (e instanceof CustomException ce) ? ce.getCode() : e.getClass().getSimpleName();
      aiCallLogService.markFailed(callId, errorCode, System.currentTimeMillis() - startedAt);
      throw e;
    }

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

  private int getChunkDailyLimit() {
    try {
      String val = adConfigService.getVal("AI_CHUNK_DAILY_LIMIT");
      if (val != null) return Integer.parseInt(val);
    } catch (NumberFormatException e) {
      log.warn("AI_CHUNK_DAILY_LIMIT 파싱 실패, 기본값 {} 사용", DEFAULT_CHUNK_DAILY_LIMIT);
    }
    return DEFAULT_CHUNK_DAILY_LIMIT;
  }

  @Override
  @Transactional
  public void evictByDiaryId(String diaryId) {
    templateResultRepository.deleteByDiaryId(diaryId);
  }
}
