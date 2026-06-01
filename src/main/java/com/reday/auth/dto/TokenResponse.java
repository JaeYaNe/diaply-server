package com.reday.auth.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TokenResponse {

  private String accessToken;
  private String refreshToken;
  private String userId;
  private String nickNm;
}
