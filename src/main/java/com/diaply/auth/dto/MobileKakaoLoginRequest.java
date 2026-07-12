package com.diaply.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class MobileKakaoLoginRequest {

  @NotBlank
  private String accessToken;
}
