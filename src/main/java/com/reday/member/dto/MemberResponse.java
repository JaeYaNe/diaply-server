package com.reday.member.dto;

import com.reday.member.entity.Member;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MemberResponse {

  private String userId;
  private String loginId;
  private String nickNm;
  private String fileId;
  private String profileIcon;
  private String serviceType;

  public static MemberResponse from(Member member) {
    return MemberResponse.builder()
        .userId(member.getId())
        .loginId(member.getLoginId())
        .nickNm(member.getNickNm())
        .fileId(member.getFileId())
        .profileIcon(member.getProfileIcon())
        .serviceType(member.getServiceType())
        .build();
  }
}
