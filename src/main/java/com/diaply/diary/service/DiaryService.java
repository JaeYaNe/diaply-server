package com.diaply.diary.service;

import com.diaply.common.dto.PageResponse;
import com.diaply.diary.dto.AiUsageResponse;
import com.diaply.diary.dto.DiaryRequest;
import com.diaply.diary.dto.DiaryResponse;
import com.diaply.diary.entity.Diary;

import java.util.List;

public interface DiaryService {

  DiaryResponse createDiary(String userId, DiaryRequest request);
  DiaryResponse getDiary(String userId, String diaryId);

  /**
   * 결과지 생성처럼 본문만 필요한 경로용 조회. 상세와 같은 열람 권한을 적용한다
   * (작성자 또는 해당 그룹 멤버). 권한 검사 없이 리포지토리를 직접 읽으면 임의의
   * diaryId 로 남의 비공개 일기가 새어 나간다.
   */
  String getReadableContent(String userId, String diaryId);
  /** 댓글·리액션처럼 일기에 딸린 기능의 권한 검사용. 상세와 같은 열람 권한을 적용한다. */
  Diary getReadableDiary(String userId, String diaryId);
  List<DiaryResponse> getMyDiaries(String userId);
  PageResponse<DiaryResponse> getGroupFeed(String userId, String groupId, int page, int size);
  List<DiaryResponse> getCalendar(String userId, int year, int month);
  List<DiaryResponse> getGroupCalendar(String userId, String groupId, int year, int month);
  boolean hasTodayGroupDiary(String userId, String groupId);
  DiaryResponse updateDiary(String userId, String diaryId, DiaryRequest request);
  void deleteDiary(String userId, String diaryId);
  DiaryResponse generateAiResult(String userId, String diaryId, String personaId);
  AiUsageResponse getAiUsage(String userId);
}
