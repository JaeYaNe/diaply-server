package com.diaply.comment.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "tb_chat",
    indexes = @Index(name = "idx_chat_diary", columnList = "diary_id")
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class Comment {

  @Id
  @Column(name = "chat_id", length = 20)
  private String id;

  @Column(name = "user_id", nullable = false, length = 20)
  private String userId;

  @Column(name = "diary_id", nullable = false, length = 20)
  private String diaryId;

  @Column(name = "content", length = 200)
  private String content;

  @Column(name = "register_date", updatable = false)
  private LocalDateTime registerDate;

  @Column(name = "update_date")
  private LocalDateTime updateDate;

  // @Builder.Default 없이는 빌더가 필드 초기화를 무시해 delYn이 null로 만들어진다.
  @Builder.Default
  @Column(name = "del_yn", length = 1, nullable = false)
  private String delYn = "N";

  @PrePersist
  public void prePersist() {
    if (this.registerDate == null) this.registerDate = LocalDateTime.now();
    if (this.delYn == null) this.delYn = "N";
  }

  public void updateContent(String content) {
    this.content = content;
    this.updateDate = LocalDateTime.now();
  }

  public void delete() {
    this.delYn = "Y";
  }
}
