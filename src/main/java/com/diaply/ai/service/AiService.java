package com.diaply.ai.service;

import java.util.Map;

public interface AiService {
  String generateReview(String diaryContent, String personaId);

  /** 어드민 테스트용: 프롬프트 미리보기 (LLM 호출 없음) */
  Map<String, String> previewPrompt(String diaryContent, String personaId);

  /** 어드민 테스트용: LLM 호출 + provider/prompt 정보 반환 */
  Map<String, String> generateReviewWithMeta(String diaryContent, String personaId);
}
