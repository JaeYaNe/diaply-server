package com.diaply.reaction.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_diary_reaction")
@IdClass(DiaryReactionId.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class DiaryReaction {

  @Id
  @Column(name = "diary_id")
  private String diaryId;

  @Id
  @Column(name = "user_id")
  private String userId;

  @Column(name = "emoji", nullable = false)
  private String emoji;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  public void updateEmoji(String emoji) { this.emoji = emoji; }
}
