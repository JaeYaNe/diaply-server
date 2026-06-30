package com.diaply.group.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class GroupRequest {

  @NotBlank @Size(max = 50)
  private String groupNm;

  @Size(max = 10)
  private String groupIcon;
}
