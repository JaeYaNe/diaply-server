package com.diaply.ai.dto;

import com.diaply.ai.entity.AiPromptTemplateEntity;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AiPromptTemplateResponse {
  private String templateId;
  private String templateType;
  private String templateNm;
  private String content;
  private String useYn;

  public static AiPromptTemplateResponse from(AiPromptTemplateEntity e) {
    return AiPromptTemplateResponse.builder()
        .templateId(e.getTemplateId())
        .templateType(e.getTemplateType())
        .templateNm(e.getTemplateNm())
        .content(e.getContent())
        .useYn(e.getUseYn())
        .build();
  }
}
