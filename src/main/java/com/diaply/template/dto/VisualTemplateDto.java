package com.diaply.template.dto;

import com.diaply.template.entity.VisualTemplateEntity;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class VisualTemplateDto {

  private String tmplKey;
  private String tmplNm;
  private String icon;
  private String aiPrompt;
  private String aiModel;
  private String useYn;
  private int    sortOrd;

  public static VisualTemplateDto from(VisualTemplateEntity e) {
    return VisualTemplateDto.builder()
        .tmplKey(e.getTmplKey())
        .tmplNm(e.getTmplNm())
        .icon(e.getIcon())
        .aiPrompt(e.getAiPrompt())
        .aiModel(e.getAiModel())
        .useYn(e.getUseYn())
        .sortOrd(e.getSortOrd())
        .build();
  }
}
