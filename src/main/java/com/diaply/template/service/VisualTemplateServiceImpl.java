package com.diaply.template.service;

import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.template.dto.VisualTemplateDto;
import com.diaply.template.dto.VisualTemplateSaveRequest;
import com.diaply.template.entity.VisualTemplateEntity;
import com.diaply.template.repository.VisualTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VisualTemplateServiceImpl implements VisualTemplateService {

  private final VisualTemplateRepository repo;

  @Override
  public List<VisualTemplateDto> findActive() {
    return repo.findByUseYnOrderBySortOrdAsc("Y").stream()
        .map(VisualTemplateDto::from).collect(Collectors.toList());
  }

  @Override
  public List<VisualTemplateDto> findAll() {
    return repo.findAllByOrderBySortOrdAsc().stream()
        .map(VisualTemplateDto::from).collect(Collectors.toList());
  }

  @Override
  @Transactional
  public VisualTemplateDto save(VisualTemplateSaveRequest req) {
    VisualTemplateEntity entity = VisualTemplateEntity.builder()
        .tmplKey(req.getTmplKey().toLowerCase())
        .tmplNm(req.getTmplNm())
        .icon(req.getIcon() != null ? req.getIcon() : "📝")
        .aiPrompt(req.getAiPrompt())
        .aiModel(req.getAiModel() != null ? req.getAiModel() : "deepseek-chat")
        .useYn(req.getUseYn() != null ? req.getUseYn() : "Y")
        .sortOrd(req.getSortOrd() != null ? req.getSortOrd() : 99)
        .build();
    return VisualTemplateDto.from(repo.save(entity));
  }

  @Override
  @Transactional
  public VisualTemplateDto update(String tmplKey, VisualTemplateSaveRequest req) {
    VisualTemplateEntity entity = repo.findById(tmplKey)
        .orElseThrow(() -> new CustomException(ErrorCode.AI_PERSONA_NOT_FOUND));
    entity.update(
        req.getTmplNm()    != null ? req.getTmplNm()    : entity.getTmplNm(),
        req.getIcon()      != null ? req.getIcon()      : entity.getIcon(),
        req.getAiPrompt()  != null ? req.getAiPrompt()  : entity.getAiPrompt(),
        req.getAiModel()   != null ? req.getAiModel()   : entity.getAiModel(),
        req.getUseYn()     != null ? req.getUseYn()     : entity.getUseYn(),
        req.getSortOrd()   != null ? req.getSortOrd()   : entity.getSortOrd()
    );
    return VisualTemplateDto.from(entity);
  }

  @Override
  @Transactional
  public void delete(String tmplKey) {
    if (!repo.existsById(tmplKey)) throw new CustomException(ErrorCode.AI_PERSONA_NOT_FOUND);
    repo.deleteById(tmplKey);
  }
}
