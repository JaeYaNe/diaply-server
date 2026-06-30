package com.diaply.comment.entity;

import com.diaply.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(
    name = "tb_chat",
    indexes = @Index(name = "idx_chat_diary", columnList = "diary_id")
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class Comment extends BaseEntity {

  @Id
  @Column(name = "chat_id", length = 20)
  private String id;

  @Column(name = "user_id", nullable = false, length = 20)
  private String userId;

  @Column(name = "diary_id", nullable = false, length = 20)
  private String diaryId;

  @Column(name = "content", length = 200)
  private String content;

  @Column(name = "update_date")
  private LocalDate updateDate;

  public void updateContent(String content) {
    this.content = content;
    this.updateDate = LocalDate.now();
  }
}
