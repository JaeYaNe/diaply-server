package com.diaply.comment.service;

import com.diaply.comment.dto.CommentRequest;
import com.diaply.comment.dto.CommentResponse;
import com.diaply.comment.entity.Comment;
import com.diaply.comment.repository.CommentRepository;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.common.util.IdGenerator;
import com.diaply.diary.entity.Diary;
import com.diaply.diary.repository.DiaryRepository;
import com.diaply.file.entity.FileInfo;
import com.diaply.file.repository.FileInfoRepository;
import com.diaply.group.repository.GroupMemberRepository;
import com.diaply.member.entity.Member;
import com.diaply.member.service.ProfileImageResolver;
import com.diaply.member.repository.MemberRepository;
import com.diaply.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentServiceImpl implements CommentService {

  private final CommentRepository commentRepository;
  private final DiaryRepository diaryRepository;
  private final GroupMemberRepository groupMemberRepository;
  private final MemberRepository memberRepository;
  private final FileInfoRepository fileInfoRepository;
  private final NotificationService notificationService;

  @Override
  @Transactional
  public CommentResponse addComment(String userId, String diaryId, CommentRequest request) {
    Diary diary = diaryRepository.findById(diaryId)
        .orElseThrow(() -> new CustomException(ErrorCode.DIARY_NOT_FOUND));

    // 본인 일기이거나 같은 그룹 멤버만 댓글 가능
    if (!diary.getUserId().equals(userId)) {
      if (diary.getGroupId() == null ||
          !groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn(diary.getGroupId(), userId, "N")) {
        throw new CustomException(ErrorCode.DIARY_ACCESS_DENIED);
      }
    }

    Comment comment = Comment.builder()
        .id(IdGenerator.generate())
        .userId(userId)
        .diaryId(diaryId)
        .content(request.getContent())
        .build();
    Comment saved = commentRepository.saveAndFlush(comment);
    Member commenter = memberRepository.findById(userId).orElse(null);
    String nickNm = commenter != null ? commenter.getNickNm() : userId;
    String profileIcon = commenter != null ? commenter.getProfileIcon() : null;
    String profileImageUrl = commenter != null ? resolveProfileImageUrl(commenter) : null;

    // 본인 일기에 본인이 댓글 달면 알림 제외 — 알림 실패 시 댓글에 영향 없도록 try-catch
    if (!diary.getUserId().equals(userId)) {
      try {
        notificationService.create(
            diary.getUserId(),
            "COMMENT",
            null,
            diaryId,
            nickNm + "님이 댓글을 달았습니다. 💬"
        );
      } catch (Exception e) {
        log.warn("댓글 알림 생성 실패 (댓글은 저장됨): {}", e.getMessage());
      }
    }

    return CommentResponse.of(saved, nickNm, profileIcon, profileImageUrl);
  }

  @Override
  public List<CommentResponse> getComments(String userId, String diaryId) {
    List<Comment> comments = commentRepository.findByDiaryIdAndDelYnOrderByRegisterDateAsc(diaryId, "N");
    Map<String, Member> memberMap = comments.stream()
        .map(Comment::getUserId)
        .distinct()
        .collect(Collectors.toMap(
            uid -> uid,
            uid -> memberRepository.findById(uid).orElse(null),
            (a, b) -> a
        ));
    return comments.stream()
        .map(c -> {
          Member m = memberMap.get(c.getUserId());
          String nickNm = m != null ? m.getNickNm() : c.getUserId();
          String profileIcon = m != null ? m.getProfileIcon() : null;
          String profileImageUrl = m != null ? resolveProfileImageUrl(m) : null;
          return CommentResponse.of(c, nickNm, profileIcon, profileImageUrl);
        })
        .collect(Collectors.toList());
  }

  @Override
  @Transactional
  public CommentResponse updateComment(String userId, String commentId, CommentRequest request) {
    Comment comment = findCommentWithAccess(userId, commentId);
    comment.updateContent(request.getContent());
    Member m = memberRepository.findById(userId).orElse(null);
    String profileIcon = m != null ? m.getProfileIcon() : null;
    String profileImageUrl = m != null ? resolveProfileImageUrl(m) : null;
    return CommentResponse.of(comment, m != null ? m.getNickNm() : userId, profileIcon, profileImageUrl);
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

  private String resolveProfileImageUrl(Member member) {
    if (member == null || member.getFileId() == null) {
      return ProfileImageResolver.resolve(member, java.util.Collections.emptyMap());
    }
    java.util.Map<String, String> uploaded = fileInfoRepository.findById(member.getFileId())
        .map(f -> java.util.Map.of(member.getFileId(), f.getFileNm()))
        .orElse(java.util.Collections.emptyMap());
    return ProfileImageResolver.resolve(member, uploaded);
  }

  private String truncate(String text, int maxLen) {
    if (text == null) return "";
    return text.length() <= maxLen ? text : text.substring(0, maxLen) + "...";
  }
}
