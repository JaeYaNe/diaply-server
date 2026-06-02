package com.reday.diary.repository;

import com.reday.diary.entity.DiaryTag;
import com.reday.diary.entity.DiaryTagId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DiaryTagRepository extends JpaRepository<DiaryTag, DiaryTagId> {

  @Query(value = "SELECT t.tag_nm FROM tb_tag t JOIN tb_diary_tag dt ON t.tag_id = dt.tag_id WHERE dt.diary_id = :diaryId", nativeQuery = true)
  List<String> findTagNamesByDiaryId(@Param("diaryId") String diaryId);

  void deleteByIdDiaryId(String diaryId);
}
