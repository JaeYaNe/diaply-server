package com.diaply.member.dto;

import com.diaply.member.entity.Member;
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
  private String profileImageUrl;
  private String serviceType;
  private String email;
  private String socialProfileUrl;

  public static MemberResponse from(Member member) {
    return of(member, null);
  }

  public static MemberResponse of(Member member, String profileImageUrl) {
    return MemberResponse.builder()
        .userId(member.getId())
        .loginId(member.getLoginId())
        .nickNm(member.getNickNm())
        .fileId(member.getFileId())
        .profileIcon(member.getProfileIcon())
        .profileImageUrl(profileImageUrl)
        .serviceType(member.getServiceType())
        .email(member.getEmail())
        .socialProfileUrl(member.getSocialProfileUrl())
        .build();
  }
}
