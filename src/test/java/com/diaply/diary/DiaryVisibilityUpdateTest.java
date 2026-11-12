package com.diaply.diary;

import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.diary.dto.DiaryRequest;
import com.diaply.diary.entity.Diary;
import com.diaply.diary.repository.DiaryRepository;
import com.diaply.diary.repository.DiaryTagRepository;
import com.diaply.diary.service.DiaryServiceImpl;
import com.diaply.comment.repository.CommentRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class DiaryVisibilityUpdateTest {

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

  private DiaryRequest request(String groupId) {
    DiaryRequest req = new DiaryRequest();
    ReflectionTestUtils.setField(req, "title", "제목");
    ReflectionTestUtils.setField(req, "content", "본문");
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
  void 비공개_일기를_해당일_일기가_이미_있는_그룹으로_이동하면_예외() {
    Diary d = diary("user-1", null);
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(d));
    given(groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn("group-1", "user-1", "N")).willReturn(true);
    given(diaryRepository.existsByUserIdAndGroupIdAndRegisterDateAndDelYn(
        eq("user-1"), eq("group-1"), any(), eq("N"))).willReturn(true);

    assertThatThrownBy(() -> diaryService.updateDiary("user-1", "diary-1", request("group-1")))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.GROUP_DIARY_ALREADY_EXISTS.getCode());
  }

  @Test
  void 충돌_없으면_비공개에서_그룹_공유로_변경된다() {
    Diary d = diary("user-1", null);
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(d));
    given(groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn("group-1", "user-1", "N")).willReturn(true);
    given(diaryRepository.existsByUserIdAndGroupIdAndRegisterDateAndDelYn(
        eq("user-1"), eq("group-1"), any(), eq("N"))).willReturn(false);
    stubResponseLoad();

    diaryService.updateDiary("user-1", "diary-1", request("group-1"));

    assertThat(d.getGroupId()).isEqualTo("group-1");
  }

  @Test
  void 그룹_일기를_비공개로_전환하면_중복_검사_없이_변경된다() {
    Diary d = diary("user-1", "group-1");
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(d));
    stubResponseLoad();

    diaryService.updateDiary("user-1", "diary-1", request(null));

    assertThat(d.getGroupId()).isNull();
  }

  @Test
  void 작성자가_아닌_그룹_멤버는_공개범위를_변경할_수_없다() {
    Diary d = diary("user-1", "group-1");
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(d));
    // 열람 권한이 있어도 막힌다. 소유자 검사가 findOwnDiary 로 앞당겨져 이 stub 은 이제 호출되지 않는다.
    lenient().when(groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn("group-1", "user-2", "N"))
        .thenReturn(true);

    assertThatThrownBy(() -> diaryService.updateDiary("user-2", "diary-1", request(null)))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.DIARY_ACCESS_DENIED.getCode());
  }
}
