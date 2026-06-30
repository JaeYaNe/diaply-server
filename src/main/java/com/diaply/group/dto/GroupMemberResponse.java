package com.diaply.group.dto;

import com.diaply.member.entity.Member;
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
  private String role;

  public static GroupMemberResponse of(Member member, String profileImageUrl,
      boolean wroteToday, String role) {
    return GroupMemberResponse.builder()
        .userId(member.getId())
        .nickNm(member.getNickNm())
        .profileIcon(member.getProfileIcon())
        .profileImageUrl(profileImageUrl)
        .wroteToday(wroteToday)
        .role(role)
        .build();
  }
}
