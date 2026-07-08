package com.diaply.template.service;

import com.diaply.template.dto.VisualTemplateDto;
import com.diaply.template.dto.VisualTemplateSaveRequest;

import java.util.List;

public interface VisualTemplateService {

  List<VisualTemplateDto> findActive();

  List<VisualTemplateDto> findAll();

  VisualTemplateDto save(VisualTemplateSaveRequest req);

  VisualTemplateDto update(String tmplKey, VisualTemplateSaveRequest req);

  void delete(String tmplKey);
}
