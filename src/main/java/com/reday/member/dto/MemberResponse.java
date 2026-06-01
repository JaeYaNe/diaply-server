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
  private String profile;
  private String serviceType;

  public static MemberResponse from(Member member) {
    return MemberResponse.builder()
        .userId(member.getId())
        .loginId(member.getLoginId())
        .nickNm(member.getNickNm())
        .profile(member.getProfile())
        .serviceType(member.getServiceType())
        .build();
  }
}
