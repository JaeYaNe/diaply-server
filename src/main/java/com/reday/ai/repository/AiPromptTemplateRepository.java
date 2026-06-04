package com.reday.ai.repository;

import com.reday.ai.entity.AiPromptTemplateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiPromptTemplateRepository extends JpaRepository<AiPromptTemplateEntity, String> {
  List<AiPromptTemplateEntity> findByUseYnOrderByTemplateId(String useYn);
}
