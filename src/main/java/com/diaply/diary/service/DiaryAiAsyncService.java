package com.diaply.diary.service;

import com.diaply.ai.service.AiService;
import com.diaply.diary.entity.Diary;
import com.diaply.diary.repository.DiaryRepository;
import com.diaply.notification.service.NotificationService;
import com.diaply.template.service.TemplateResultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiaryAiAsyncService {

  private final DiaryRepository diaryRepository;
  private final AiService aiService;
  private final NotificationService notificationService;
  private final TemplateResultService templateResultService;

  @Async
  @Transactional
  public void generateAsync(String diaryId, String userId, String personaId, String content) {
    try {
      String result = aiService.generateReview(content, personaId);
      Diary diary = diaryRepository.findById(diaryId).orElse(null);
      if (diary == null) return;
      diary.saveAiResult(result, personaId);
      diary.updateAiStatus("DONE");
      diaryRepository.save(diary);
      templateResultService.evictByDiaryId(diaryId);
      notificationService.create(userId, "AI", null, diaryId, "AI 총평이 완성됐습니다. ✨");
    } catch (Exception e) {
      log.error("AI 비동기 생성 실패 diaryId={}: {}", diaryId, e.getMessage());
      diaryRepository.findById(diaryId).ifPresent(diary -> {
        diary.updateAiStatus("FAILED");
        diaryRepository.save(diary);
      });
    }
  }
}
