package com.reday.diary.dto;

import com.reday.diary.entity.Diary;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class DiaryResponse {

  private String diaryId;
  private String userId;
  private String groupId;
  private String title;
  private String content;
  private String aiResult;
  private String emoji;
  private String fileGrpId;
  private LocalDate registerDate;
  private LocalDate updateDate;

  public static DiaryResponse from(Diary diary) {
    return DiaryResponse.builder()
        .diaryId(diary.getId())
        .userId(diary.getUserId())
        .groupId(diary.getGroupId())
        .title(diary.getTitle())
        .content(diary.getContent())
        .aiResult(diary.getAiResult())
        .emoji(diary.getEmoji())
        .fileGrpId(diary.getFileGrpId())
        .registerDate(diary.getRegisterDate())
        .updateDate(diary.getUpdateDate())
        .build();
  }
}
