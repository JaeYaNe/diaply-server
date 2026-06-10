package com.reday.group.dto;

import com.reday.member.entity.Member;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class GroupMemberResponse {

  private String userId;
  private String nickNm;
  private String profileIcon;
  private String profileImageUrl;
  private boolean wroteToday;

  public static GroupMemberResponse of(Member member, String profileImageUrl, boolean wroteToday) {
    return GroupMemberResponse.builder()
        .userId(member.getId())
        .nickNm(member.getNickNm())
        .profileIcon(member.getProfileIcon())
        .profileImageUrl(profileImageUrl)
        .wroteToday(wroteToday)
        .build();
  }
}
