package com.diaply.ai.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_ai_prompt_template")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class AiPromptTemplateEntity {

  @Id
  @Column(name = "template_id", length = 30)
  private String templateId;

  @Column(name = "template_type", nullable = false, length = 30)
  private String templateType;

  @Column(name = "template_nm", nullable = false, length = 100)
  private String templateNm;

  @Column(name = "content", nullable = false, columnDefinition = "TEXT")
  private String content;

  @Column(name = "use_yn", nullable = false, length = 1)
  private String useYn;

  public void updateContent(String content) {
    this.content = content;
  }

  public void updateUseYn(String useYn) {
    this.useYn = useYn;
  }
}
