package com.reday.ai.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class GrokRequest {

  private String model;
  private List<Message> messages;

  @Getter
  @Builder
  public static class Message {
    private String role;
    private String content;
  }
}
