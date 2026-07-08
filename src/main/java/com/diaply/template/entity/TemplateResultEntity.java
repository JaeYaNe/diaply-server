package com.diaply.template.entity;

import com.diaply.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_template_result")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class TemplateResultEntity extends BaseEntity {

  @Id
  @Column(name = "result_id", length = 20)
  private String resultId;

  @Column(name = "diary_id", nullable = false, length = 20)
  private String diaryId;

  @Column(name = "tmpl_key", nullable = false, length = 30)
  private String tmplKey;

  @Column(name = "result_content", nullable = false, columnDefinition = "TEXT")
  private String resultContent;
}
