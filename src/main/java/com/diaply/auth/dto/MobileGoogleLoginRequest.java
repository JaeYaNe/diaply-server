package com.diaply.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class MobileGoogleLoginRequest {

  @NotBlank
  private String idToken;
}
