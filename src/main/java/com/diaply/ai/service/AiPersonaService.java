package com.diaply.ai.service;

import com.diaply.ai.dto.AiPersonaCreateRequest;
import com.diaply.ai.dto.AiPersonaResponse;
import com.diaply.ai.dto.AiPersonaUpdateRequest;
import com.diaply.ai.dto.AiPromptTemplateResponse;
import com.diaply.ai.dto.AiPromptTemplateUpdateRequest;
import com.diaply.ai.entity.AiPersonaEntity;

import java.util.List;

public interface AiPersonaService {
  List<AiPersonaResponse> findAllPersonas();
  AiPersonaEntity findPersonaById(String personaId);
  String buildSystemPrompt(String personaId);
  AiPersonaResponse createPersona(AiPersonaCreateRequest request);
  AiPersonaResponse updatePersona(String personaId, AiPersonaUpdateRequest request);
  void deletePersona(String personaId);

  List<AiPromptTemplateResponse> findAllTemplates();
  AiPromptTemplateResponse updateTemplate(String templateId, AiPromptTemplateUpdateRequest request);
}
