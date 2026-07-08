package com.diaply.report.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_report")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class ReportEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "report_id")
  private Long reportId;

  @Column(name = "reporter_id", length = 30, nullable = false)
  private String reporterId;

  @Column(name = "target_type", length = 10, nullable = false)
  private String targetType;

  @Column(name = "target_id", length = 30, nullable = false)
  private String targetId;

  @Column(name = "reason_cd", length = 20, nullable = false)
  private String reasonCd;

  @Column(name = "content", columnDefinition = "TEXT")
  private String content;

  @Column(name = "target_owner_id", length = 30)
  private String targetOwnerId;

  @Column(name = "target_snapshot", columnDefinition = "TEXT")
  private String targetSnapshot;

  @Builder.Default
  @Column(name = "status", length = 10)
  private String status = "PENDING";

  @CreatedDate
  @Column(name = "register_date", updatable = false)
  private LocalDateTime registerDate;

  @Column(name = "update_date")
  private LocalDateTime updateDate;

  public void updateStatus(String status) {
    this.status = status;
    this.updateDate = LocalDateTime.now();
  }
}
