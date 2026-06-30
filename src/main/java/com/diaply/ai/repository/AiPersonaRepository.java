package com.diaply.ai.repository;

import com.diaply.ai.entity.AiPersonaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiPersonaRepository extends JpaRepository<AiPersonaEntity, String> {
  List<AiPersonaEntity> findByUseYnOrderByDisplayOrderAsc(String useYn);
}
