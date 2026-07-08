package com.diaply.template.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_visual_template")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class VisualTemplateEntity {

  @Id
  @Column(name = "tmpl_key", length = 30)
  private String tmplKey;

  @Column(name = "tmpl_nm", nullable = false, length = 100)
  private String tmplNm;

  @Column(name = "icon", nullable = false, length = 10)
  private String icon;

  @Column(name = "ai_prompt", nullable = false, columnDefinition = "TEXT")
  private String aiPrompt;

  @Column(name = "ai_model", nullable = false, length = 30)
  private String aiModel;

  @Column(name = "use_yn", nullable = false, length = 1)
  private String useYn;

  @Column(name = "sort_ord", nullable = false)
  private int sortOrd;

  public void update(String tmplNm, String icon, String aiPrompt, String aiModel, String useYn, int sortOrd) {
    this.tmplNm    = tmplNm;
    this.icon      = icon;
    this.aiPrompt  = aiPrompt;
    this.aiModel   = aiModel;
    this.useYn     = useYn;
    this.sortOrd   = sortOrd;
  }
}
