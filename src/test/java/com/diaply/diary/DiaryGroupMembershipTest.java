package com.diaply.diary;

import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.diary.dto.DiaryRequest;
import com.diaply.diary.entity.Diary;
import com.diaply.diary.repository.DiaryRepository;
import com.diaply.diary.service.DiaryServiceImpl;
import com.diaply.group.repository.GroupMemberRepository;
import com.diaply.notification.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/** 강퇴된 멤버나 groupId 만 아는 사람이 그 그룹 피드에 글을 올리거나 옮기면 안 된다. */
@ExtendWith(MockitoExtension.class)
class DiaryGroupMembershipTest {

  @Mock DiaryRepository diaryRepository;
  @Mock GroupMemberRepository groupMemberRepository;
  @Mock NotificationService notificationService;

  @InjectMocks DiaryServiceImpl diaryService;

  private DiaryRequest request(String groupId) {
    DiaryRequest req = new DiaryRequest();
    ReflectionTestUtils.setField(req, "title", "제목");
    ReflectionTestUtils.setField(req, "content", "본문");
    ReflectionTestUtils.setField(req, "groupId", groupId);
    return req;
  }

  @Test
  void 강퇴된_멤버는_그_그룹에_일기를_올릴_수_없다() {
    given(groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn("group-1", "kicked", "N"))
        .willReturn(false);

    assertThatThrownBy(() -> diaryService.createDiary("kicked", request("group-1")))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.GROUP_ACCESS_DENIED.getCode());

    verify(diaryRepository, never()).saveAndFlush(any());
    verifyNoInteractions(notificationService);
  }

  @Test
  void 내_일기를_멤버가_아닌_그룹으로_옮길_수_없다() {
    Diary mine = Diary.builder().id("diary-1").userId("user-1").title("t").content("c").build();
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(mine));
    given(groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn("other-group", "user-1", "N"))
        .willReturn(false);

    assertThatThrownBy(() -> diaryService.updateDiary("user-1", "diary-1", request("other-group")))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.GROUP_ACCESS_DENIED.getCode());

    assertThat(mine.getGroupId()).isNull();
  }
}
