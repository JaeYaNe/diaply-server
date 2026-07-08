package com.diaply.report.repository;

import com.diaply.report.entity.ReportEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<ReportEntity, Long> {
  boolean existsByReporterIdAndTargetTypeAndTargetId(String reporterId, String targetType, String targetId);
  Page<ReportEntity> findByStatusOrderByRegisterDateDesc(String status, Pageable pageable);
  long countByStatus(String status);
}
