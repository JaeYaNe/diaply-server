package com.diaply.ai.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AiPromptTemplateUpdateRequest {
  private String content;
  private String useYn;
}
