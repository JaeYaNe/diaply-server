package com.diaply.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class SignupRequest {

  @NotBlank @Size(min = 4, max = 50)
  private String loginId;

  @NotBlank @Size(min = 8, max = 20)
  private String password;

  @NotBlank @Size(min = 2, max = 15)
  private String nickname;
}
