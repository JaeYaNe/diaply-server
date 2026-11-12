package com.diaply.notification;

import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.diary.repository.DiaryRepository;
import com.diaply.group.repository.GroupMemberRepository;
import com.diaply.member.repository.MemberRepository;
import com.diaply.notification.service.NotificationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class PokeLimitTest {

  @Mock GroupMemberRepository groupMemberRepository;
  @Mock DiaryRepository diaryRepository;
  @Mock MemberRepository memberRepository;

  @InjectMocks NotificationServiceImpl notificationService;

  @Test
  void 멤버가_아니면_남의_그룹을_찌를_수_없다() {
    given(groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn("group-1", "stranger", "N"))
        .willReturn(false);

    assertThatThrownBy(() -> notificationService.pokeGroup("stranger", "group-1"))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.GROUP_ACCESS_DENIED.getCode());
  }

  @Test
  void 같은_그룹은_하루에_한_번만_찌른다() {
    given(groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn("group-1", "user-1", "N"))
        .willReturn(true);
    lenient().when(memberRepository.findById(anyString())).thenReturn(Optional.empty());
    lenient().when(groupMemberRepository.findByIdGroupIdAndDelYn("group-1", "N")).thenReturn(List.of());
    lenient().when(diaryRepository.findByGroupIdAndRegisterDateAndDelYn(any(), any(), any())).thenReturn(List.of());

    assertThatCode(() -> notificationService.pokeGroup("user-1", "group-1")).doesNotThrowAnyException();
    assertThatThrownBy(() -> notificationService.pokeGroup("user-1", "group-1"))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.POKE_ALREADY_SENT.getCode());
  }
}
