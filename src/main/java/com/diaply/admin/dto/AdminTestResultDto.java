package com.diaply.admin.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminTestResultDto {
  private Long   logId;
  private String personaId;
  private String diaryContent;
  private String systemPrompt;
  private String userMessage;
  private String llmResult;
  private String provider;
  private Long   elapsedMs;
}
