package com.diaply.diary.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

import java.util.List;

@Getter
public class DiaryRequest {

  @NotBlank
  private String title;

  @NotBlank
  private String content;

  private String groupId;
  private String emoji;
  private List<String> tags;
  private String fileGrpId;
}
