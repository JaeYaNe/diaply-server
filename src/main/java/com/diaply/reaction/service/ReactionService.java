package com.diaply.reaction.service;

import com.diaply.reaction.dto.ReactionSummary;

import java.util.List;

public interface ReactionService {
  List<ReactionSummary> getReactions(String diaryId, String userId);
  List<ReactionSummary> toggle(String diaryId, String userId, String emoji);
}
