package com.diaply.ai.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class GrokRequest {

  private String model;
  private List<Message> messages;
  private Integer max_tokens;
  private Double temperature;

  @Getter
  @Builder
  public static class Message {
    private String role;
    private String content;
  }
}
