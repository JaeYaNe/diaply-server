package com.reday.diary.repository;

import com.reday.diary.entity.Diary;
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

  @Query("SELECT COUNT(d) FROM Diary d WHERE d.userId = :userId AND d.aiResultDate = :today AND d.delYn = 'N'")
  long countTodayAiUsage(@Param("userId") String userId, @Param("today") LocalDate today);

  @Query("SELECT COUNT(DISTINCT d.userId) FROM Diary d WHERE d.groupId = :groupId AND d.registerDate = :date AND d.delYn = 'N'")
  long countTodayWritersByGroupId(@Param("groupId") String groupId, @Param("date") LocalDate date);

  boolean existsByUserIdAndGroupIdAndRegisterDateAndDelYn(String userId, String groupId, LocalDate registerDate, String delYn);

  List<Diary> findByGroupIdAndDelYnOrderByRegisterDateDesc(String groupId, String delYn, Pageable pageable);

  List<Diary> findByGroupIdAndRegisterDateAndDelYn(String groupId, LocalDate registerDate, String delYn);

  List<Diary> findByGroupIdAndRegisterDateBetweenAndDelYnOrderByRegisterDateAsc(
      String groupId, LocalDate from, LocalDate to, String delYn);
}
