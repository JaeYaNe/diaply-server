package com.diaply.diary;

import com.diaply.comment.repository.CommentRepository;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.diary.entity.Diary;
import com.diaply.diary.repository.DiaryRepository;
import com.diaply.diary.repository.DiaryTagRepository;
import com.diaply.diary.service.DiaryServiceImpl;
import com.diaply.group.repository.GroupMemberRepository;
import com.diaply.member.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

/**
 * 결과지(비주얼 템플릿) 생성에 쓰는 본문 조회.
 *
 * <p>기존 VisualTemplateController 는 DiaryRepository 로 직접 조회해 접근 검사를 전혀 하지
 * 않았다. 로그인만 하면 임의의 diaryId 를 넘겨 남의 비공개 일기 본문을 AI 가공 결과로 받아
 * 볼 수 있었다. 열람 권한은 일기 상세와 같아야 한다 — 작성자 또는 해당 그룹 멤버.
 */
@ExtendWith(MockitoExtension.class)
class DiaryReadableContentTest {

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

  private Diary diary(String userId, String groupId) {
    return Diary.builder()
        .id("diary-1")
        .userId(userId)
        .groupId(groupId)
        .title("제목")
        .content("[{\"type\":\"text\",\"content\":\"비밀 일기\"}]")
        .build();
  }

  @Test
  void 작성자는_본문을_읽는다() {
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(diary("user-1", null)));

    assertThat(diaryService.getReadableContent("user-1", "diary-1")).contains("비밀 일기");
  }

  @Test
  void 같은_그룹_멤버는_본문을_읽는다() {
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(diary("user-1", "group-1")));
    given(groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn("group-1", "user-2", "N"))
        .willReturn(true);

    assertThat(diaryService.getReadableContent("user-2", "diary-1")).contains("비밀 일기");
  }

  // 핵심 회귀: 이 검사가 없으면 결과지 API 로 남의 일기 본문이 새어 나간다.
  @Test
  void 무관한_사용자는_남의_비공개_일기_본문을_읽을_수_없다() {
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(diary("user-1", null)));

    assertThatThrownBy(() -> diaryService.getReadableContent("stranger", "diary-1"))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.DIARY_ACCESS_DENIED.getCode());
  }

  @Test
  void 그룹에_속하지_않은_사용자는_그룹_일기_본문을_읽을_수_없다() {
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(diary("user-1", "group-1")));
    given(groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn("group-1", "stranger", "N"))
        .willReturn(false);

    assertThatThrownBy(() -> diaryService.getReadableContent("stranger", "diary-1"))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.DIARY_ACCESS_DENIED.getCode());
  }

  @Test
  void 없는_일기는_DIARY_NOT_FOUND() {
    given(diaryRepository.findById("diary-1")).willReturn(Optional.empty());

    assertThatThrownBy(() -> diaryService.getReadableContent("user-1", "diary-1"))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.DIARY_NOT_FOUND.getCode());
  }
}
