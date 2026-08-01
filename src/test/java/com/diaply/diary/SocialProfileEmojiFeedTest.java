package com.diaply.diary;

import com.diaply.comment.repository.CommentRepository;
import com.diaply.diary.dto.DiaryResponse;
import com.diaply.diary.entity.Diary;
import com.diaply.diary.repository.DiaryRepository;
import com.diaply.diary.repository.DiaryTagRepository;
import com.diaply.diary.service.DiaryServiceImpl;
import com.diaply.group.repository.GroupMemberRepository;
import com.diaply.member.entity.Member;
import com.diaply.member.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.lenient;

/**
 * 마이페이지에서 프로필 이모지를 바꿔도 피드·상세의 작성자 아바타가 그대로이던 문제.
 *
 * <p>원인은 우선순위 규칙(사진 > 이모지 > 소셜사진)이 서비스마다 복붙돼 있고 마이페이지만
 * 고쳐진 것이었다. 일기 경로는 fileId 가 없으면 무조건 socialProfileUrl 을 내려서, 소셜
 * 로그인 회원은 이모지를 골라도 카카오·구글 사진이 계속 보였다. ID/PW 회원은
 * socialProfileUrl 이 비어 있어 증상이 드러나지 않는다.
 */
@ExtendWith(MockitoExtension.class)
class SocialProfileEmojiFeedTest {

  @Mock DiaryRepository diaryRepository;
  @Mock com.diaply.diary.mapper.DiaryMapper diaryMapper;
  @Mock GroupMemberRepository groupMemberRepository;
  @Mock com.diaply.diary.repository.TagRepository tagRepository;
  @Mock DiaryTagRepository diaryTagRepository;
  @Mock com.diaply.file.repository.FileInfoRepository fileInfoRepository;
  @Mock MemberRepository memberRepository;
  @Mock CommentRepository commentRepository;
  @Mock com.diaply.notification.service.NotificationService notificationService;
  @Mock com.diaply.template.service.TemplateResultService templateResultService;
  @Mock com.diaply.ad.service.AdConfigService adConfigService;
  @Mock com.diaply.credit.service.CreditService creditService;
  @Mock com.diaply.diary.service.DiaryAiAsyncService diaryAiAsyncService;

  @InjectMocks DiaryServiceImpl diaryService;

  /** 카카오·구글로 가입해 소셜 사진 URL을 가진 회원이 이모지를 고른 상태. */
  private Member socialMemberWithEmoji() {
    return Member.builder()
        .id("u1")
        .loginId("kakao_1")
        .nickNm("민재")
        .fileId(null)
        .profileIcon("🐼")
        .socialProfileUrl("https://kakao/profile.jpg")
        .build();
  }

  private Diary diary() {
    return Diary.builder()
        .id("diary-1")
        .userId("u1")
        .groupId("group-1")
        .title("제목")
        .content("본문")
        .build();
  }

  private void stubCommonLookups() {
    lenient().when(diaryTagRepository.findTagNamesByDiaryId(anyString()))
        .thenReturn(Collections.emptyList());
    lenient().when(commentRepository.countByDiaryIdAndDelYn(anyString(), eq("N")))
        .thenReturn(0L);
  }

  @Test
  void 상세_이모지를_고른_소셜회원에게_소셜사진을_내리지_않는다() {
    stubCommonLookups();
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(diary()));
    given(memberRepository.findById("u1")).willReturn(Optional.of(socialMemberWithEmoji()));

    DiaryResponse res = diaryService.getDiary("u1", "diary-1");

    assertThat(res.getProfileIcon()).isEqualTo("🐼");
    assertThat(res.getProfileImageUrl()).isNull();
  }

  @Test
  void 피드_이모지를_고른_소셜회원에게_소셜사진을_내리지_않는다() {
    stubCommonLookups();
    given(groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn("group-1", "u1", "N"))
        .willReturn(true);
    given(diaryMapper.findGroupFeed(eq("group-1"), any(Integer.class), any(Integer.class)))
        .willReturn(List.of(diary()));
    given(memberRepository.findAllById(any()))
        .willReturn(List.of(socialMemberWithEmoji()));
    lenient().when(diaryTagRepository.findTagsByDiaryIds(anyList()))
        .thenReturn(Collections.emptyList());
    lenient().when(commentRepository.countGroupedByDiaryIds(anyList()))
        .thenReturn(Collections.emptyList());
    lenient().when(fileInfoRepository.findAllById(any()))
        .thenReturn(Collections.emptyList());

    var page = diaryService.getGroupFeed("u1", "group-1", 0, 10);

    assertThat(page.getContent()).hasSize(1);
    DiaryResponse res = page.getContent().get(0);
    assertThat(res.getProfileIcon()).isEqualTo("🐼");
    assertThat(res.getProfileImageUrl()).isNull();
  }
}
