package com.reday.comment.service;

import com.reday.comment.dto.CommentRequest;
import com.reday.comment.dto.CommentResponse;
import com.reday.comment.entity.Comment;
import com.reday.comment.repository.CommentRepository;
import com.reday.common.exception.CustomException;
import com.reday.common.exception.ErrorCode;
import com.reday.common.util.IdGenerator;
import com.reday.diary.entity.Diary;
import com.reday.diary.repository.DiaryRepository;
import com.reday.member.repository.MemberRepository;
import com.reday.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentServiceImpl implements CommentService {

  private final CommentRepository commentRepository;
  private final DiaryRepository diaryRepository;
  private final MemberRepository memberRepository;
  private final NotificationService notificationService;

  @Override
  @Transactional
  public CommentResponse addComment(String userId, String diaryId, CommentRequest request) {
    Diary diary = diaryRepository.findById(diaryId)
        .orElseThrow(() -> new CustomException(ErrorCode.DIARY_NOT_FOUND));

    Comment comment = Comment.builder()
        .id(IdGenerator.generate())
        .userId(userId)
        .diaryId(diaryId)
        .content(request.getContent())
        .build();
    Comment saved = commentRepository.saveAndFlush(comment);
    String nickNm = memberRepository.findById(userId).map(m -> m.getNickNm()).orElse(userId);

    // 본인 일기에 본인이 댓글 달면 알림 제외
    if (!diary.getUserId().equals(userId)) {
      notificationService.create(
          diary.getUserId(),
          "COMMENT",
          null,
          diaryId,
          "새 댓글이 달렸어요: " + truncate(request.getContent(), 50)
      );
    }

    return CommentResponse.from(saved, nickNm);
  }

  @Override
  public List<CommentResponse> getComments(String userId, String diaryId) {
    List<Comment> comments = commentRepository.findByDiaryIdAndDelYnOrderByRegisterDateAsc(diaryId, "N");
    Map<String, String> nickNmMap = comments.stream()
        .map(Comment::getUserId)
        .distinct()
        .collect(Collectors.toMap(
            uid -> uid,
            uid -> memberRepository.findById(uid)
                .map(m -> m.getNickNm()).orElse(uid)
        ));
    return comments.stream()
        .map(c -> CommentResponse.from(c, nickNmMap.get(c.getUserId())))
        .collect(Collectors.toList());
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

  private String truncate(String text, int maxLen) {
    if (text == null) return "";
    return text.length() <= maxLen ? text : text.substring(0, maxLen) + "...";
  }
}
