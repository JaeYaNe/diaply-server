package com.reday.diary.service;

import com.reday.ai.service.AiService;
import com.reday.common.exception.CustomException;
import com.reday.common.exception.ErrorCode;
import com.reday.common.util.IdGenerator;
import com.reday.diary.dto.DiaryRequest;
import com.reday.diary.dto.DiaryResponse;
import com.reday.diary.entity.Diary;
import com.reday.diary.mapper.DiaryMapper;
import com.reday.diary.repository.DiaryRepository;
import com.reday.group.repository.GroupMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DiaryServiceImpl implements DiaryService {

  private final DiaryRepository diaryRepository;
  private final DiaryMapper diaryMapper;
  private final GroupMemberRepository groupMemberRepository;
  private final AiService aiService;

  @Override
  @Transactional
  public DiaryResponse createDiary(String userId, DiaryRequest request) {
    Diary diary = Diary.builder()
        .id(IdGenerator.generate())
        .userId(userId)
        .groupId(request.getGroupId())
        .title(request.getTitle())
        .content(request.getContent())
        .emoji(request.getEmoji())
        .build();
    return DiaryResponse.from(diaryRepository.save(diary));
  }

  @Override
  public DiaryResponse getDiary(String userId, String diaryId) {
    return DiaryResponse.from(findDiaryWithAccess(userId, diaryId));
  }

  @Override
  public List<DiaryResponse> getMyDiaries(String userId) {
    return diaryRepository.findByUserIdAndDelYnOrderByRegisterDateDesc(userId, "N").stream()
        .map(DiaryResponse::from).collect(Collectors.toList());
  }

  @Override
  public List<DiaryResponse> getGroupFeed(String userId, String groupId) {
    if (!groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn(groupId, userId, "N")) {
      throw new CustomException(ErrorCode.GROUP_ACCESS_DENIED);
    }
    return diaryMapper.findGroupFeed(groupId).stream()
        .map(DiaryResponse::from).collect(Collectors.toList());
  }

  @Override
  public List<DiaryResponse> getCalendar(String userId, int year, int month) {
    LocalDate from = LocalDate.of(year, month, 1);
    LocalDate to = from.withDayOfMonth(from.lengthOfMonth());
    return diaryRepository
        .findByUserIdAndRegisterDateBetweenAndDelYnOrderByRegisterDateDesc(userId, from, to, "N")
        .stream().map(DiaryResponse::from).collect(Collectors.toList());
  }

  @Override
  @Transactional
  public DiaryResponse updateDiary(String userId, String diaryId, DiaryRequest request) {
    Diary diary = findDiaryWithAccess(userId, diaryId);
    diary.update(request.getTitle(), request.getContent());
    return DiaryResponse.from(diary);
  }

  @Override
  @Transactional
  public void deleteDiary(String userId, String diaryId) {
    findDiaryWithAccess(userId, diaryId).delete();
  }

  @Override
  @Transactional
  public DiaryResponse generateAiResult(String userId, String diaryId, com.reday.ai.dto.AiPersona persona) {
    Diary diary = findDiaryWithAccess(userId, diaryId);
    String result = aiService.generateReview(diary.getContent(), persona);
    diary.saveAiResult(result);
    return DiaryResponse.from(diary);
  }

  private Diary findDiaryWithAccess(String userId, String diaryId) {
    Diary diary = diaryRepository.findById(diaryId)
        .orElseThrow(() -> new CustomException(ErrorCode.DIARY_NOT_FOUND));
    if ("Y".equals(diary.getDelYn())) throw new CustomException(ErrorCode.DIARY_NOT_FOUND);
    if (!diary.getUserId().equals(userId)) {
      if (diary.getGroupId() == null ||
          !groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn(diary.getGroupId(), userId, "N")) {
        throw new CustomException(ErrorCode.DIARY_ACCESS_DENIED);
      }
    }
    return diary;
  }
}
