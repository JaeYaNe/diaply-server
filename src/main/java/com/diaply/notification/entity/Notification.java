package com.diaply.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "tb_notice",
    indexes = @Index(name = "idx_notice_user", columnList = "user_id, read_yn")
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class Notification {

  @Id
  @Column(name = "notice_id", length = 20)
  private String id;

  @Column(name = "user_id", nullable = false, length = 20)
  private String userId;

  @Column(name = "group_id", length = 20)
  private String groupId;

  @Column(name = "diary_id", length = 20)
  private String diaryId;

  @Column(name = "type_id", nullable = false, length = 20)
  private String typeId;

  @Column(name = "content", length = 255)
  private String content;

  @Builder.Default
  @Column(name = "read_yn", length = 1, nullable = false)
  private String readYn = "N";

  @CreatedDate
  @Column(name = "register_date", updatable = false)
  private LocalDateTime registerDate;

  public void markAsRead() {
    this.readYn = "Y";
  }
}
