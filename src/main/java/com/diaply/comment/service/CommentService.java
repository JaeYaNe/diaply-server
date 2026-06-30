package com.diaply.comment.service;

import com.diaply.comment.dto.CommentRequest;
import com.diaply.comment.dto.CommentResponse;

import java.util.List;

public interface CommentService {

  CommentResponse addComment(String userId, String diaryId, CommentRequest request);
  List<CommentResponse> getComments(String userId, String diaryId);
  CommentResponse updateComment(String userId, String commentId, CommentRequest request);
  void deleteComment(String userId, String commentId);
}
