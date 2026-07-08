package com.diaply.template.repository;

import com.diaply.template.entity.VisualTemplateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VisualTemplateRepository extends JpaRepository<VisualTemplateEntity, String> {

  List<VisualTemplateEntity> findByUseYnOrderBySortOrdAsc(String useYn);

  List<VisualTemplateEntity> findAllByOrderBySortOrdAsc();
}
