package com.diaply.diary;

import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.comment.repository.CommentRepository;
import com.diaply.diary.dto.DiaryRequest;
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
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.lenient;

/**
 * 일기 수정·삭제는 작성자만 할 수 있다.
 *
 * <p>기존 구현은 열람 권한 검사(findDiaryWithAccess)를 그대로 재사용해 같은 그룹의 다른 멤버도
 * 남의 일기를 고치거나 지울 수 있었다. 공개범위 변경에만 소유자 검사가 걸려 있었다.
 */
@ExtendWith(MockitoExtension.class)
class DiaryOwnershipTest {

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
      .content("본문")
      .build();
  }

  /** 그룹은 그대로 두고 본문만 바꾸는 요청. 공개범위 변경 분기를 타지 않는다. */
  private DiaryRequest request(String groupId) {
    DiaryRequest req = new DiaryRequest();
    ReflectionTestUtils.setField(req, "title", "고친 제목");
    ReflectionTestUtils.setField(req, "content", "고친 본문");
    ReflectionTestUtils.setField(req, "groupId", groupId);
    return req;
  }

  private void stubResponseLoad() {
    lenient().when(memberRepository.findById(anyString())).thenReturn(Optional.empty());
    lenient().when(commentRepository.countByDiaryIdAndDelYn(anyString(), eq("N"))).thenReturn(0L);
    lenient().when(diaryTagRepository.findTagNamesByDiaryId(anyString()))
        .thenReturn(Collections.emptyList());
  }

  @Test
  void 그룹_멤버는_남의_일기_본문을_수정할_수_없다() {
    Diary d = diary("user-1", "group-1");
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(d));
    // 열람 권한은 있는 상태 — 이 stub 이 없으면 멤버가 아닌 사용자가 되어 결함 경로를 타지 않는다
    lenient().when(groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn("group-1", "user-2", "N"))
        .thenReturn(true);

    assertThatThrownBy(() -> diaryService.updateDiary("user-2", "diary-1", request("group-1")))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.DIARY_ACCESS_DENIED.getCode());

    assertThat(d.getTitle()).isEqualTo("제목");
  }

  @Test
  void 그룹_멤버는_남의_일기를_삭제할_수_없다() {
    Diary d = diary("user-1", "group-1");
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(d));
    lenient().when(groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn("group-1", "user-2", "N"))
        .thenReturn(true);

    assertThatThrownBy(() -> diaryService.deleteDiary("user-2", "diary-1"))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.DIARY_ACCESS_DENIED.getCode());

    assertThat(d.getDelYn()).isNotEqualTo("Y");
  }

  @Test
  void 작성자는_자기_일기를_수정할_수_있다() {
    Diary d = diary("user-1", "group-1");
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(d));
    stubResponseLoad();

    diaryService.updateDiary("user-1", "diary-1", request("group-1"));

    assertThat(d.getTitle()).isEqualTo("고친 제목");
  }

  @Test
  void 작성자는_자기_일기를_삭제할_수_있다() {
    Diary d = diary("user-1", "group-1");
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(d));

    diaryService.deleteDiary("user-1", "diary-1");

    assertThat(d.getDelYn()).isEqualTo("Y");
  }

  @Test
  void 없는_일기를_수정하면_DIARY_NOT_FOUND() {
    given(diaryRepository.findById("diary-1")).willReturn(Optional.empty());

    assertThatThrownBy(() -> diaryService.updateDiary("user-1", "diary-1", request(null)))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.DIARY_NOT_FOUND.getCode());
  }
}
