package com.diaply.comment.dto;

import com.diaply.comment.entity.Comment;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class CommentResponse {

  private String chatId;
  private String diaryId;
  private String userId;
  private String nickNm;
  private String profileIcon;
  private String profileImageUrl;
  private String content;
  private LocalDateTime registerDate;

  public static CommentResponse from(Comment comment) {
    return CommentResponse.builder()
        .chatId(comment.getId())
        .diaryId(comment.getDiaryId())
        .userId(comment.getUserId())
        .content(comment.getContent())
        .registerDate(comment.getRegisterDate())
        .build();
  }

  public static CommentResponse of(Comment comment, String nickNm, String profileIcon, String profileImageUrl) {
    return CommentResponse.builder()
        .chatId(comment.getId())
        .diaryId(comment.getDiaryId())
        .userId(comment.getUserId())
        .nickNm(nickNm)
        .profileIcon(profileIcon)
        .profileImageUrl(profileImageUrl)
        .content(comment.getContent())
        .registerDate(comment.getRegisterDate())
        .build();
  }
}
