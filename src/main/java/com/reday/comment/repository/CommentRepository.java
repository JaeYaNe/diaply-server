package com.reday.comment.repository;

import com.reday.comment.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, String> {

  List<Comment> findByDiaryIdAndDelYnOrderByRegisterDateAsc(String diaryId, String delYn);
  long countByDiaryIdAndDelYn(String diaryId, String delYn);
}
