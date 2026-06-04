package com.reday.diary.dto;

import com.reday.diary.entity.Diary;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Getter
@Builder
public class DiaryResponse {

  private String diaryId;
  private String userId;
  private String nickNm;
  private long commentCount;
  private String groupId;
  private String title;
  private String content;
  private String aiResult;
  private String emoji;
  private String fileGrpId;
  private String imageUrl;
  private List<String> tags;
  private LocalDate registerDate;
  private LocalDate updateDate;

  public static DiaryResponse from(Diary diary, List<String> tags, String imageUrl, String nickNm, long commentCount) {
    return DiaryResponse.builder()
        .diaryId(diary.getId())
        .userId(diary.getUserId())
        .nickNm(nickNm)
        .commentCount(commentCount)
        .groupId(diary.getGroupId())
        .title(diary.getTitle())
        .content(diary.getContent())
        .aiResult(diary.getAiResult())
        .emoji(diary.getEmoji())
        .fileGrpId(diary.getFileGrpId())
        .imageUrl(imageUrl)
        .tags(tags != null ? tags : Collections.emptyList())
        .registerDate(diary.getRegisterDate())
        .updateDate(diary.getUpdateDate())
        .build();
  }

  public static DiaryResponse from(Diary diary, List<String> tags, String imageUrl) {
    return from(diary, tags, imageUrl, null, 0);
  }

  public static DiaryResponse from(Diary diary, List<String> tags) {
    return from(diary, tags, null, null, 0);
  }
}
