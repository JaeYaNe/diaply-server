package com.diaply.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class CommentRequest {

  @NotBlank @Size(max = 500)
  private String content;
}
