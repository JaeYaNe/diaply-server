package com.reday.admin.repository;

import com.reday.admin.entity.AdminPromptLogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminPromptLogRepository extends JpaRepository<AdminPromptLogEntity, Long> {
  Page<AdminPromptLogEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
