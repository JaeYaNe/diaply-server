package com.reday.diary.service;

import com.reday.common.dto.PageResponse;
import com.reday.diary.dto.DiaryRequest;
import com.reday.diary.dto.DiaryResponse;

import java.util.List;

public interface DiaryService {

  DiaryResponse createDiary(String userId, DiaryRequest request);
  DiaryResponse getDiary(String userId, String diaryId);
  List<DiaryResponse> getMyDiaries(String userId);
  PageResponse<DiaryResponse> getGroupFeed(String userId, String groupId, int page, int size);
  List<DiaryResponse> getCalendar(String userId, int year, int month);
  List<DiaryResponse> getGroupCalendar(String userId, String groupId, int year, int month);
  boolean hasTodayGroupDiary(String userId, String groupId);
  DiaryResponse updateDiary(String userId, String diaryId, DiaryRequest request);
  void deleteDiary(String userId, String diaryId);
  DiaryResponse generateAiResult(String userId, String diaryId, String personaId);
}
