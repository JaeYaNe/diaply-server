package com.reday.group.dto;

import com.reday.group.entity.Group;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class GroupResponse {

  private String groupId;
  private String groupNm;
  private String joinCode;
  private LocalDate registerDate;
  private long memberCount;
  private long todayDiaryCount;
  private String latestDiaryTitle;
  private String latestDiaryContent;

  public static GroupResponse from(Group group, long memberCount, long todayDiaryCount, String latestDiaryTitle, String latestDiaryContent) {
    return GroupResponse.builder()
        .groupId(group.getId())
        .groupNm(group.getGroupNm())
        .joinCode(group.getJoinCode())
        .registerDate(group.getRegisterDate())
        .memberCount(memberCount)
        .todayDiaryCount(todayDiaryCount)
        .latestDiaryTitle(latestDiaryTitle)
        .latestDiaryContent(latestDiaryContent)
        .build();
  }

  public static GroupResponse from(Group group) {
    return from(group, 0, 0, null, null);
  }
}
