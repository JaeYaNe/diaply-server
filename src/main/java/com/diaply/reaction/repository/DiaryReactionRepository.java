package com.diaply.reaction.repository;

import com.diaply.reaction.entity.DiaryReaction;
import com.diaply.reaction.entity.DiaryReactionId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DiaryReactionRepository extends JpaRepository<DiaryReaction, DiaryReactionId> {
  List<DiaryReaction> findByDiaryId(String diaryId);
  Optional<DiaryReaction> findByDiaryIdAndUserId(String diaryId, String userId);
  List<DiaryReaction> findByDiaryIdIn(List<String> diaryIds);
}
