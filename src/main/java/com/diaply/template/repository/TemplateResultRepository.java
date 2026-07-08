package com.diaply.template.repository;

import com.diaply.template.entity.TemplateResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface TemplateResultRepository extends JpaRepository<TemplateResultEntity, String> {

  Optional<TemplateResultEntity> findByDiaryIdAndTmplKey(String diaryId, String tmplKey);

  @Modifying
  @Query("DELETE FROM TemplateResultEntity t WHERE t.diaryId = :diaryId")
  void deleteByDiaryId(String diaryId);
}
