package com.diaply.comment;

import com.diaply.comment.dto.CommentResponse;
import com.diaply.comment.entity.Comment;
import com.diaply.comment.repository.CommentRepository;
import com.diaply.comment.service.CommentServiceImpl;
import com.diaply.diary.repository.DiaryRepository;
import com.diaply.file.repository.FileInfoRepository;
import com.diaply.group.repository.GroupMemberRepository;
import com.diaply.member.entity.Member;
import com.diaply.member.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

/**
 * 댓글 작성자 아바타도 일기 피드와 같은 우선순위를 따라야 한다.
 * 이모지를 고른 소셜 로그인 회원에게 소셜 사진 URL이 내려가면 이모지가 가려진다.
 */
@ExtendWith(MockitoExtension.class)
class CommentProfileEmojiTest {

  @Mock CommentRepository commentRepository;
  @Mock DiaryRepository diaryRepository;
  @Mock GroupMemberRepository groupMemberRepository;
  @Mock MemberRepository memberRepository;
  @Mock FileInfoRepository fileInfoRepository;
  @Mock com.diaply.notification.service.NotificationService notificationService;

  @InjectMocks CommentServiceImpl service;

  @Test
  void 이모지를_고른_소셜회원의_댓글에는_소셜사진을_내리지_않는다() {
    Member social = Member.builder()
        .id("u1")
        .loginId("kakao_1")
        .nickNm("민재")
        .fileId(null)
        .profileIcon("🐼")
        .socialProfileUrl("https://kakao/profile.jpg")
        .build();
    Comment comment = Comment.builder()
        .id("c1")
        .diaryId("d1")
        .userId("u1")
        .content("댓글")
        .build();
    given(commentRepository.findByDiaryIdAndDelYnOrderByRegisterDateAsc("d1", "N"))
        .willReturn(List.of(comment));
    given(memberRepository.findById("u1")).willReturn(Optional.of(social));

    List<CommentResponse> res = service.getComments("u1", "d1");

    assertThat(res).hasSize(1);
    assertThat(res.get(0).getProfileIcon()).isEqualTo("🐼");
    assertThat(res.get(0).getProfileImageUrl()).isNull();
  }

  @Test
  void 이모지가_없으면_소셜사진을_그대로_쓴다() {
    Member social = Member.builder()
        .id("u1")
        .loginId("kakao_1")
        .nickNm("민재")
        .socialProfileUrl("https://kakao/profile.jpg")
        .build();
    Comment comment = Comment.builder()
        .id("c1")
        .diaryId("d1")
        .userId("u1")
        .content("댓글")
        .build();
    given(commentRepository.findByDiaryIdAndDelYnOrderByRegisterDateAsc(eq("d1"), eq("N")))
        .willReturn(List.of(comment));
    given(memberRepository.findById("u1")).willReturn(Optional.of(social));

    List<CommentResponse> res = service.getComments("u1", "d1");

    assertThat(res.get(0).getProfileImageUrl()).isEqualTo("https://kakao/profile.jpg");
  }
}
