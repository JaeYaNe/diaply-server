package com.reday.ai.repository;

import com.reday.ai.entity.AiPersonaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiPersonaRepository extends JpaRepository<AiPersonaEntity, String> {
  List<AiPersonaEntity> findByUseYnOrderByDisplayOrderAsc(String useYn);
}
