package com.diaply.ai.dto;

import com.diaply.ai.entity.AiPersonaEntity;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AiPersonaResponse {
  private String personaId;
  private String personaNm;
  private String emoji;
  private String personaDesc;
  private int    displayOrder;
  private String useYn;

  public static AiPersonaResponse from(AiPersonaEntity e) {
    return AiPersonaResponse.builder()
        .personaId(e.getPersonaId())
        .personaNm(e.getPersonaNm())
        .emoji(e.getEmoji())
        .personaDesc(e.getPersonaDesc())
        .displayOrder(e.getDisplayOrder())
        .useYn(e.getUseYn())
        .build();
  }
}
