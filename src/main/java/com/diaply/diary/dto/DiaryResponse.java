package com.diaply.diary.dto;

import com.diaply.diary.entity.Diary;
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
  private String profileIcon;
  private String profileImageUrl;
  private long commentCount;
  private String groupId;
  private String title;
  private String content;
  private String aiResult;
  private String aiPersonaId;
  private String aiStatus;
  private String emoji;
  private String fileGrpId;
  private String imageUrl;
  private List<String> imageUrls;
  private List<String> tags;
  private LocalDate registerDate;
  private LocalDate updateDate;

  public static DiaryResponse from(
      Diary diary, List<String> tags, List<String> imageUrls,
      String nickNm, String profileIcon, String profileImageUrl, long commentCount) {
    String first = (imageUrls != null && !imageUrls.isEmpty()) ? imageUrls.get(0) : null;
    return DiaryResponse.builder()
        .diaryId(diary.getId())
        .userId(diary.getUserId())
        .nickNm(nickNm)
        .profileIcon(profileIcon)
        .profileImageUrl(profileImageUrl)
        .commentCount(commentCount)
        .groupId(diary.getGroupId())
        .title(diary.getTitle())
        .content(diary.getContent())
        .aiResult(diary.getAiResult())
        .aiPersonaId(diary.getAiPersonaId())
        .aiStatus(diary.getAiStatus())
        .emoji(diary.getEmoji())
        .fileGrpId(diary.getFileGrpId())
        .imageUrl(first)
        .imageUrls(imageUrls != null ? imageUrls : Collections.emptyList())
        .tags(tags != null ? tags : Collections.emptyList())
        .registerDate(diary.getRegisterDate())
        .updateDate(diary.getUpdateDate())
        .build();
  }

  public static DiaryResponse from(Diary diary, List<String> tags, List<String> imageUrls, String nickNm, long commentCount) {
    return from(diary, tags, imageUrls, nickNm, null, null, commentCount);
  }

  public static DiaryResponse from(Diary diary, List<String> tags, List<String> imageUrls) {
    return from(diary, tags, imageUrls, null, null, null, 0);
  }

  public static DiaryResponse from(Diary diary, List<String> tags) {
    return from(diary, tags, Collections.emptyList(), null, null, null, 0);
  }
}
