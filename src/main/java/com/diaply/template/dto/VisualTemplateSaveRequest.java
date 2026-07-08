package com.diaply.template.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VisualTemplateSaveRequest {

  @NotBlank private String tmplKey;
  @NotBlank private String tmplNm;
            private String icon;
  @NotBlank private String aiPrompt;
            private String aiModel;
            private String useYn;
            private Integer sortOrd;
}
