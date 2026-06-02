package com.reday.comment.dto;

import com.reday.comment.entity.Comment;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class CommentResponse {

  private String chatId;
  private String diaryId;
  private String userId;
  private String nickNm;
  private String content;
  private LocalDate registerDate;

  public static CommentResponse from(Comment comment) {
    return CommentResponse.builder()
        .chatId(comment.getId())
        .diaryId(comment.getDiaryId())
        .userId(comment.getUserId())
        .content(comment.getContent())
        .registerDate(comment.getRegisterDate())
        .build();
  }

  public static CommentResponse from(Comment comment, String nickNm) {
    return CommentResponse.builder()
        .chatId(comment.getId())
        .diaryId(comment.getDiaryId())
        .userId(comment.getUserId())
        .nickNm(nickNm)
        .content(comment.getContent())
        .registerDate(comment.getRegisterDate())
        .build();
  }
}
