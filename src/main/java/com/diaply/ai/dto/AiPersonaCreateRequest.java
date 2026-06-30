package com.diaply.ai.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AiPersonaCreateRequest {
  private String personaId;
  private String personaNm;
  private String emoji;
  private String useGrok;
  private String personaDesc;
  private int    displayOrder;
  private String useYn;
}
