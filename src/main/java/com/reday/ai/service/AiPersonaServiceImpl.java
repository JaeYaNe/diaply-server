package com.reday.ai.service;

import com.reday.ai.dto.AiPersonaCreateRequest;
import com.reday.ai.dto.AiPersonaResponse;
import com.reday.ai.dto.AiPersonaUpdateRequest;
import com.reday.ai.dto.AiPromptTemplateResponse;
import com.reday.ai.dto.AiPromptTemplateUpdateRequest;
import com.reday.ai.entity.AiPersonaEntity;
import com.reday.ai.entity.AiPromptTemplateEntity;
import com.reday.ai.repository.AiPersonaRepository;
import com.reday.ai.repository.AiPromptTemplateRepository;
import com.reday.common.exception.CustomException;
import com.reday.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AiPersonaServiceImpl implements AiPersonaService {

  private final AiPersonaRepository        personaRepository;
  private final AiPromptTemplateRepository templateRepository;

  @Override
  public List<AiPersonaResponse> findAllPersonas() {
    return personaRepository.findByUseYnOrderByDisplayOrderAsc("Y")
        .stream().map(AiPersonaResponse::from).collect(Collectors.toList());
  }

  @Override
  public AiPersonaEntity findPersonaById(String personaId) {
    return personaRepository.findById(personaId)
        .filter(p -> "Y".equals(p.getUseYn()))
        .orElseThrow(() -> new CustomException(ErrorCode.AI_PERSONA_NOT_FOUND));
  }

  @Override
  public String buildSystemPrompt(String personaId) {
    AiPersonaEntity persona = findPersonaById(personaId);

    Map<String, String> templates = templateRepository.findByUseYnOrderByTemplateId("Y")
        .stream().collect(Collectors.toMap(AiPromptTemplateEntity::getTemplateId, AiPromptTemplateEntity::getContent));

    String injectionGuard = templates.getOrDefault("INJECTION_GUARD", "");
    String roleLock       = templates.getOrDefault("ROLE_LOCK", "");
    String outputRule     = templates.getOrDefault("OUTPUT_RULE", "");

    return injectionGuard + "\n\n"
        + roleLock + "\n\n"
        + "[페르소나]\n" + persona.getPersonaDesc() + "\n\n"
        + outputRule;
  }

  @Override
  @Transactional
  public AiPersonaResponse createPersona(AiPersonaCreateRequest req) {
    if (personaRepository.existsById(req.getPersonaId())) {
      throw new CustomException(ErrorCode.AI_PERSONA_NOT_FOUND);
    }
    AiPersonaEntity entity = AiPersonaEntity.builder()
        .personaId(req.getPersonaId().toUpperCase())
        .personaNm(req.getPersonaNm())
        .emoji(req.getEmoji())
        .useGrok(req.getUseGrok() != null ? req.getUseGrok() : "N")
        .personaDesc(req.getPersonaDesc())
        .displayOrder(req.getDisplayOrder())
        .useYn(req.getUseYn() != null ? req.getUseYn() : "Y")
        .build();
    return AiPersonaResponse.from(personaRepository.save(entity));
  }

  @Override
  @Transactional
  public AiPersonaResponse updatePersona(String personaId, AiPersonaUpdateRequest request) {
    AiPersonaEntity persona = personaRepository.findById(personaId)
        .orElseThrow(() -> new CustomException(ErrorCode.AI_PERSONA_NOT_FOUND));
    persona.update(
        request.getPersonaNm(), request.getEmoji(), request.getUseGrok(),
        request.getPersonaDesc(), request.getDisplayOrder(), request.getUseYn());
    return AiPersonaResponse.from(persona);
  }

  @Override
  @Transactional
  public void deletePersona(String personaId) {
    if (!personaRepository.existsById(personaId)) {
      throw new CustomException(ErrorCode.AI_PERSONA_NOT_FOUND);
    }
    personaRepository.deleteById(personaId);
  }

  @Override
  public List<AiPromptTemplateResponse> findAllTemplates() {
    return templateRepository.findByUseYnOrderByTemplateId("Y")
        .stream().map(AiPromptTemplateResponse::from).collect(Collectors.toList());
  }

  @Override
  @Transactional
  public AiPromptTemplateResponse updateTemplate(String templateId, AiPromptTemplateUpdateRequest request) {
    AiPromptTemplateEntity tmpl = templateRepository.findById(templateId)
        .orElseThrow(() -> new CustomException(ErrorCode.AI_PERSONA_NOT_FOUND));
    if (request.getContent() != null) tmpl.updateContent(request.getContent());
    if (request.getUseYn()   != null) tmpl.updateUseYn(request.getUseYn());
    return AiPromptTemplateResponse.from(tmpl);
  }
}
