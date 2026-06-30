package com.diaply.admin.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_test_ai_prompt_log")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class AdminPromptLogEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "log_id")
  private Long logId;

  @Column(name = "persona_id", length = 20)
  private String personaId;

  @Column(name = "diary_content", columnDefinition = "TEXT")
  private String diaryContent;

  @Column(name = "system_prompt", columnDefinition = "TEXT")
  private String systemPrompt;

  @Column(name = "user_message", columnDefinition = "TEXT")
  private String userMessage;

  @Column(name = "llm_result", columnDefinition = "TEXT")
  private String llmResult;

  @Column(name = "provider", length = 20)
  private String provider;

  @Column(name = "elapsed_ms")
  private Long elapsedMs;

  @CreatedDate
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;
}
