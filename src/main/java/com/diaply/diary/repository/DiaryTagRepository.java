package com.diaply.diary.repository;

import com.diaply.diary.entity.DiaryTag;
import com.diaply.diary.entity.DiaryTagId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DiaryTagRepository extends JpaRepository<DiaryTag, DiaryTagId> {

  @Query(value = "SELECT t.tag_nm FROM tb_tag t JOIN tb_diary_tag dt ON t.tag_id = dt.tag_id WHERE dt.diary_id = :diaryId", nativeQuery = true)
  List<String> findTagNamesByDiaryId(@Param("diaryId") String diaryId);

  @Query(value = "SELECT dt.diary_id AS diaryId, t.tag_nm AS tagNm FROM tb_diary_tag dt JOIN tb_tag t ON t.tag_id = dt.tag_id WHERE dt.diary_id IN (:diaryIds)", nativeQuery = true)
  List<DiaryTagRecord> findTagsByDiaryIds(@Param("diaryIds") List<String> diaryIds);

  void deleteByIdDiaryId(String diaryId);

  interface DiaryTagRecord {
    String getDiaryId();
    String getTagNm();
  }
}
