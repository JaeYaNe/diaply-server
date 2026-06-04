package com.reday.ai.service;

import com.reday.ai.dto.AiPersonaResponse;
import com.reday.ai.dto.AiPersonaUpdateRequest;
import com.reday.ai.dto.AiPromptTemplateResponse;
import com.reday.ai.dto.AiPromptTemplateUpdateRequest;
import com.reday.ai.entity.AiPersonaEntity;

import java.util.List;

public interface AiPersonaService {
  List<AiPersonaResponse> findAllPersonas();
  AiPersonaEntity findPersonaById(String personaId);
  String buildSystemPrompt(String personaId);
  AiPersonaResponse updatePersona(String personaId, AiPersonaUpdateRequest request);

  List<AiPromptTemplateResponse> findAllTemplates();
  AiPromptTemplateResponse updateTemplate(String templateId, AiPromptTemplateUpdateRequest request);
}
