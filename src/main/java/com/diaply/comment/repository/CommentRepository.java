package com.diaply.comment.repository;

import com.diaply.comment.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, String> {

  List<Comment> findByDiaryIdAndDelYnOrderByRegisterDateAsc(String diaryId, String delYn);
  long countByDiaryIdAndDelYn(String diaryId, String delYn);

  @org.springframework.data.jpa.repository.Query("SELECT c.diaryId AS diaryId, COUNT(c) AS cnt FROM Comment c WHERE c.diaryId IN :diaryIds AND c.delYn = 'N' GROUP BY c.diaryId")
  List<DiaryCommentCount> countGroupedByDiaryIds(@org.springframework.data.repository.query.Param("diaryIds") List<String> diaryIds);

  interface DiaryCommentCount {
    String getDiaryId();
    Long getCnt();
  }
}
