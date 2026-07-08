package com.diaply.credit.repository;

import com.diaply.credit.entity.CreditHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;

public interface CreditHistoryRepository extends JpaRepository<CreditHistory, Long> {

  @Query("SELECT COALESCE(SUM(h.amount), 0) FROM CreditHistory h WHERE h.amount > 0 AND h.createdAt >= :from")
  long sumEarnedSince(@Param("from") LocalDateTime from);
}
