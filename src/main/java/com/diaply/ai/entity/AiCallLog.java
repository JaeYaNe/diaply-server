package com.diaply.ai.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_ai_call_log")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class AiCallLog {

  /** 한도 계산에서 제외되는 상태 — 한도 초과로 되돌린 선점 행 */
  public static final String STATUS_CANCELED = "CANCELED";

  @Id
  @Column(name = "call_id", length = 20)
  private String callId;

  @Column(name = "user_id", nullable = false, length = 50)
  private String userId;

  @Column(name = "diary_id", length = 20)
  private String diaryId;

  @Column(name = "call_type", nullable = false, length = 20)
  private String callType;

  @Column(name = "tmpl_key", length = 30)
  private String tmplKey;

  @Column(name = "provider", length = 20)
  private String provider;

  @Column(name = "model", length = 30)
  private String model;

  @Column(name = "status", nullable = false, length = 20)
  private String status;

  @Column(name = "error_code", length = 50)
  private String errorCode;

  @Column(name = "elapsed_ms")
  private Integer elapsedMs;

  @Column(name = "reg_dt", nullable = false)
  private LocalDateTime regDt;

  @PrePersist
  void prePersist() {
    if (this.regDt == null) this.regDt = LocalDateTime.now();
  }

  public void markDone(long elapsedMs) {
    this.status    = "DONE";
    this.elapsedMs = (int) elapsedMs;
  }

  public void markFailed(String errorCode, long elapsedMs) {
    this.status    = "FAILED";
    this.errorCode = errorCode;
    this.elapsedMs = (int) elapsedMs;
  }

  public void setProviderAndModel(String provider, String model) {
    this.provider = provider;
    this.model    = model;
  }

  public void cancel() {
    this.status = STATUS_CANCELED;
  }
}
