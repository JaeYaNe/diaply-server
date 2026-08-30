package com.diaply.ai.repository;

import com.diaply.ai.entity.AiCallLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AiCallLogRepository extends JpaRepository<AiCallLog, String> {

  /**
   * 한도 계산용 사용량. CANCELED(한도 초과로 되돌린 선점)는 제외하고, 실패한 호출은 포함한다 —
   * 실패해도 토큰은 이미 나갔다.
   */
  @Query("""
      SELECT COUNT(l) FROM AiCallLog l
       WHERE l.userId = :userId AND l.callType = :callType
         AND l.status <> 'CANCELED'
         AND l.regDt >= :from AND l.regDt < :to
      """)
  long countUsage(@Param("userId") String userId, @Param("callType") String callType,
                  @Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

  @Query("""
      SELECT COUNT(l) FROM AiCallLog l
       WHERE l.status <> 'CANCELED' AND l.regDt >= :from AND l.regDt < :to
      """)
  long countAllUsage(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

  @Query("""
      SELECT COUNT(l) FROM AiCallLog l
       WHERE l.status = 'FAILED' AND l.regDt >= :from AND l.regDt < :to
      """)
  long countFailed(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

  @Query("""
      SELECT AVG(l.elapsedMs) FROM AiCallLog l
       WHERE l.status = 'DONE' AND l.regDt >= :from AND l.regDt < :to
      """)
  Double avgElapsedMs(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

  /** [일자(yyyy-MM-dd), 호출 수] */
  @Query(value = """
      SELECT to_char(reg_dt, 'YYYY-MM-DD') AS d, COUNT(*) AS cnt
        FROM tb_ai_call_log
       WHERE status <> 'CANCELED' AND reg_dt >= :from
       GROUP BY 1 ORDER BY 1 DESC
      """, nativeQuery = true)
  List<Object[]> countByDate(@Param("from") LocalDateTime from);

  /** [회원 ID, 호출 수] 상위 10명 */
  @Query(value = """
      SELECT user_id, COUNT(*) AS cnt
        FROM tb_ai_call_log
       WHERE status <> 'CANCELED' AND reg_dt >= :from AND reg_dt < :to
       GROUP BY user_id ORDER BY cnt DESC LIMIT 10
      """, nativeQuery = true)
  List<Object[]> topUsers(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
