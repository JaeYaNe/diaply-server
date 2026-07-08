package com.diaply.diary.entity;

import com.diaply.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(
    name = "tb_diary",
    indexes = {
        @Index(name = "idx_diary_user",  columnList = "user_id"),
        @Index(name = "idx_diary_group", columnList = "group_id")
    }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class Diary extends BaseEntity {

  @Id
  @Column(name = "diary_id", length = 20)
  private String id;

  @Column(name = "user_id", nullable = false, length = 20)
  private String userId;

  @Column(name = "group_id", length = 20)
  private String groupId;

  @Column(name = "title", length = 100)
  private String title;

  @Column(name = "content", columnDefinition = "TEXT")
  private String content;

  @Column(name = "ai_result", columnDefinition = "TEXT")
  private String aiResult;

  @Column(name = "ai_persona_id", length = 50)
  private String aiPersonaId;

  @Column(name = "ai_status", length = 10)
  private String aiStatus; // null=미생성, PENDING=생성중, DONE=완료, FAILED=실패

  @Column(name = "emoji", length = 10)
  private String emoji;

  @Column(name = "file_grp_id", length = 20)
  private String fileGrpId;

  @Column(name = "update_date")
  private LocalDate updateDate;

  @Column(name = "ai_result_date")
  private LocalDate aiResultDate;

  public void update(String title, String content, String emoji, String fileGrpId) {
    this.title = title;
    this.content = content;
    if (emoji != null) this.emoji = emoji;
    if (fileGrpId != null) this.fileGrpId = fileGrpId;
    this.aiResult = null;
    this.aiPersonaId = null;
    this.aiStatus = null;
    this.updateDate = LocalDate.now();
  }

  public void saveAiResult(String aiResult, String personaId) {
    this.aiResult = aiResult;
    this.aiPersonaId = personaId;
    this.aiResultDate = LocalDate.now();
  }

  public void updateAiStatus(String status) { this.aiStatus = status; }

  public void updateGroupId(String groupId) { this.groupId = groupId; }
}
