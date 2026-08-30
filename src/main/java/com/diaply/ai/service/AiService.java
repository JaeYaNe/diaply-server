package com.diaply.ai.service;

import java.util.Map;

public interface AiService {
  String generateReview(String diaryContent, String personaId);

  /** 어드민 테스트용: 프롬프트 미리보기 (LLM 호출 없음) */
  Map<String, String> previewPrompt(String diaryContent, String personaId);

  /** 어드민 테스트용: LLM 호출 + provider/prompt 정보 반환 */
  Map<String, String> generateReviewWithMeta(String diaryContent, String personaId);

  /** 결과 템플릿용 AI 청킹 — 일기 내용을 템플릿 타입에 맞는 JSON으로 변환 */
  String generateTemplateChunk(String diaryContent, String tmplKey);

  /** 총평에 쓰는 모델명 — 호출 로그 기록용 */
  String activeModel();
}
