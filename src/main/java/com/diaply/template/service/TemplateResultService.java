package com.diaply.template.service;

public interface TemplateResultService {
  String getOrGenerate(String userId, String diaryContent, String diaryId, String tmplKey);
  void evictByDiaryId(String diaryId);
}
