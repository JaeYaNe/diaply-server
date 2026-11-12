package com.diaply.reaction.service;

import com.diaply.diary.service.DiaryService;
import com.diaply.reaction.dto.ReactionSummary;
import com.diaply.reaction.entity.DiaryReaction;
import com.diaply.reaction.repository.DiaryReactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReactionServiceImpl implements ReactionService {

  private final DiaryReactionRepository reactionRepository;
  private final DiaryService diaryService;

  @Override
  @Transactional
  public List<ReactionSummary> toggle(String diaryId, String userId, String emoji) {
    diaryService.getReadableDiary(userId, diaryId);
    Optional<DiaryReaction> existing = reactionRepository.findByDiaryIdAndUserId(diaryId, userId);
    if (existing.isEmpty()) {
      reactionRepository.save(DiaryReaction.builder()
          .diaryId(diaryId)
          .userId(userId)
          .emoji(emoji)
          .createdAt(LocalDateTime.now())
          .build());
    } else if (existing.get().getEmoji().equals(emoji)) {
      reactionRepository.delete(existing.get());
    } else {
      existing.get().updateEmoji(emoji);
    }
    return getReactions(diaryId, userId);
  }

  @Override
  public List<ReactionSummary> getReactions(String diaryId, String userId) {
    diaryService.getReadableDiary(userId, diaryId);
    List<DiaryReaction> all = reactionRepository.findByDiaryId(diaryId);
    Map<String, Long> counts = all.stream()
        .collect(Collectors.groupingBy(DiaryReaction::getEmoji, Collectors.counting()));
    Optional<String> myEmoji = all.stream()
        .filter(r -> r.getUserId().equals(userId))
        .map(DiaryReaction::getEmoji)
        .findFirst();
    return counts.entrySet().stream()
        .map(e -> new ReactionSummary(
            e.getKey(),
            e.getValue(),
            myEmoji.map(m -> m.equals(e.getKey())).orElse(false)))
        .collect(Collectors.toList());
  }
}
