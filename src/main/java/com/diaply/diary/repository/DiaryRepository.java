package com.diaply.diary.repository;

import com.diaply.diary.entity.Diary;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface DiaryRepository extends JpaRepository<Diary, String> {

  List<Diary> findByUserIdAndDelYnOrderByRegisterDateDesc(String userId, String delYn);
  List<Diary> findByUserIdAndRegisterDateBetweenAndDelYnOrderByRegisterDateDesc(
      String userId, LocalDate from, LocalDate to, String delYn);

  // AI 사용량 집계는 tb_ai_call_log 로 옮겼다(AiCallLogRepository). ai_result_date 기준 집계는
  // 재생성·실패·동시 요청을 세지 못해 한도의 근거가 될 수 없다.

  @Query("SELECT COUNT(DISTINCT d.userId) FROM Diary d WHERE d.groupId = :groupId AND d.registerDate = :date AND d.delYn = 'N'")
  long countTodayWritersByGroupId(@Param("groupId") String groupId, @Param("date") LocalDate date);

  boolean existsByUserIdAndGroupIdAndRegisterDateAndDelYn(String userId, String groupId, LocalDate registerDate, String delYn);

  List<Diary> findByGroupIdAndDelYnOrderByRegisterDateDesc(String groupId, String delYn, Pageable pageable);

  List<Diary> findByGroupIdAndRegisterDateAndDelYn(String groupId, LocalDate registerDate, String delYn);

  List<Diary> findByGroupIdInAndRegisterDateAndDelYn(List<String> groupIds, LocalDate registerDate, String delYn);

  @Query(value = "SELECT DISTINCT ON (d.group_id) d.* FROM tb_diary d WHERE d.group_id IN :groupIds AND d.del_yn = 'N' ORDER BY d.group_id, d.register_date DESC", nativeQuery = true)
  List<Diary> findLatestPerGroup(@Param("groupIds") List<String> groupIds);

  List<Diary> findByGroupIdAndRegisterDateBetweenAndDelYnOrderByRegisterDateAsc(
      String groupId, LocalDate from, LocalDate to, String delYn);

  @Query("SELECT COUNT(d) FROM Diary d WHERE d.delYn = 'N'")
  long countActiveDiaries();

  @Query("SELECT COUNT(d) FROM Diary d WHERE d.registerDate = :today AND d.delYn = 'N'")
  long countDiariesToday(@Param("today") LocalDate today);

  @Query(value = "SELECT register_date, COUNT(*) FROM tb_diary WHERE del_yn = 'N' AND register_date >= :from GROUP BY register_date ORDER BY register_date", nativeQuery = true)
  List<Object[]> countDiariesByDate(@Param("from") LocalDate from);

  boolean existsByUserIdAndRegisterDateAndDelYn(String userId, LocalDate registerDate, String delYn);
}
