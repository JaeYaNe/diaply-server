package com.reday.comment.service;

import com.reday.comment.dto.CommentRequest;
import com.reday.comment.dto.CommentResponse;
import com.reday.comment.entity.Comment;
import com.reday.comment.repository.CommentRepository;
import com.reday.common.exception.CustomException;
import com.reday.common.exception.ErrorCode;
import com.reday.common.util.IdGenerator;
import com.reday.diary.repository.DiaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentServiceImpl implements CommentService {

  private final CommentRepository commentRepository;
  private final DiaryRepository diaryRepository;

  @Override
  @Transactional
  public CommentResponse addComment(String userId, String diaryId, CommentRequest request) {
    if (!diaryRepository.existsById(diaryId)) {
      throw new CustomException(ErrorCode.DIARY_NOT_FOUND);
    }
    Comment comment = Comment.builder()
        .id(IdGenerator.generate())
        .userId(userId)
        .diaryId(diaryId)
        .content(request.getContent())
        .build();
    return CommentResponse.from(commentRepository.save(comment));
  }

  @Override
  public List<CommentResponse> getComments(String userId, String diaryId) {
    return commentRepository.findByDiaryIdAndDelYnOrderByRegisterDateAsc(diaryId, "N").stream()
        .map(CommentResponse::from).collect(Collectors.toList());
  }

  @Override
  @Transactional
  public CommentResponse updateComment(String userId, String commentId, CommentRequest request) {
    Comment comment = findCommentWithAccess(userId, commentId);
    comment.updateContent(request.getContent());
    return CommentResponse.from(comment);
  }

  @Override
  @Transactional
  public void deleteComment(String userId, String commentId) {
    findCommentWithAccess(userId, commentId).delete();
  }

  private Comment findCommentWithAccess(String userId, String commentId) {
    Comment comment = commentRepository.findById(commentId)
        .orElseThrow(() -> new CustomException(ErrorCode.COMMENT_NOT_FOUND));
    if (!comment.getUserId().equals(userId)) {
      throw new CustomException(ErrorCode.COMMENT_ACCESS_DENIED);
    }
    return comment;
  }
}
