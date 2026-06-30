package com.diaply.ai.repository;

import com.diaply.ai.entity.AiPromptTemplateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiPromptTemplateRepository extends JpaRepository<AiPromptTemplateEntity, String> {
  List<AiPromptTemplateEntity> findByUseYnOrderByTemplateId(String useYn);
}
