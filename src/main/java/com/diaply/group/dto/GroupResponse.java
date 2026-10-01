package com.diaply.group.dto;

import com.diaply.group.entity.Group;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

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
  private List<String> nonWriterNames;
  private String groupIcon;
  private String groupImageUrl;
  private String myRole;
  // 그룹에 1명 이상 쓴 날이 끊기지 않고 이어진 일수. 0이면 연속 아님.
  private int streakDays;

  public static GroupResponse from(Group group, long memberCount, long todayDiaryCount,
      String latestDiaryTitle, String latestDiaryContent, List<String> nonWriterNames,
      String groupImageUrl, String myRole, int streakDays) {
    return GroupResponse.builder()
        .groupId(group.getId())
        .groupNm(group.getGroupNm())
        .joinCode(group.getJoinCode())
        .registerDate(group.getRegisterDate())
        .memberCount(memberCount)
        .todayDiaryCount(todayDiaryCount)
        .latestDiaryTitle(latestDiaryTitle)
        .latestDiaryContent(latestDiaryContent)
        .nonWriterNames(nonWriterNames)
        .groupIcon(group.getGroupIcon())
        .groupImageUrl(groupImageUrl)
        .myRole(myRole)
        .streakDays(streakDays)
        .build();
  }

  public static GroupResponse from(Group group) {
    return from(group, 0, 0, null, null, List.of(), null, null, 0);
  }
}
