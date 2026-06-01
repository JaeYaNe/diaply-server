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

  public static GroupResponse from(Group group) {
    return GroupResponse.builder()
        .groupId(group.getId())
        .groupNm(group.getGroupNm())
        .joinCode(group.getJoinCode())
        .registerDate(group.getRegisterDate())
        .build();
  }
}
