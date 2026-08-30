package com.diaply.diary;

import com.diaply.ai.service.AiCallLogService;
import com.diaply.comment.repository.CommentRepository;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.diary.dto.AiUsageResponse;
import com.diaply.diary.entity.Diary;
import com.diaply.diary.repository.DiaryRepository;
import com.diaply.diary.repository.DiaryTagRepository;
import com.diaply.diary.service.DiaryAiAsyncService;
import com.diaply.diary.service.DiaryServiceImpl;
import com.diaply.group.repository.GroupMemberRepository;
import com.diaply.member.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * AI 총평 일일 한도는 호출 수를 세야 한다.
 *
 * <p>기존 구현은 tb_diary.ai_result_date 가 오늘인 일기 행 수를 셌다. 그 값은 성공한 호출에만
 * 기록되고 일기 하나당 한 번뿐이라, 같은 일기 재생성·실패한 호출·동시 요청이 전부 한도를
 * 빠져나갔다. 이제는 호출마다 tb_ai_call_log 에 자리를 먼저 잡고 그 행을 센다.
 */
@ExtendWith(MockitoExtension.class)
class AiDailyLimitTest {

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
  @Mock DiaryAiAsyncService diaryAiAsyncService;
  @Mock AiCallLogService aiCallLogService;

  @InjectMocks DiaryServiceImpl diaryService;

  private Diary ownDiary() {
    Diary diary = Diary.builder()
        .id("diary-1")
        .userId("user-1")
        .title("제목")
        .content("본문")
        .build();
    // registerDate 는 BaseEntity 의 감사 필드라 빌더로 못 넣는다. 7일 만료 검사를 태우려면 필요하다.
    ReflectionTestUtils.setField(diary, "registerDate", LocalDate.now());
    return diary;
  }

  private void stubResponseLoad() {
    lenient().when(memberRepository.findById(anyString())).thenReturn(Optional.empty());
    lenient().when(commentRepository.countByDiaryIdAndDelYn(anyString(), eq("N"))).thenReturn(0L);
    lenient().when(diaryTagRepository.findTagNamesByDiaryId(anyString()))
        .thenReturn(Collections.emptyList());
  }

  @Test
  void 같은_일기를_다시_생성해도_호출마다_한도를_소모한다() {
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(ownDiary()));
    given(adConfigService.getVal("AI_DAILY_LIMIT")).willReturn("3");
    given(aiCallLogService.reserve("user-1", "diary-1", AiCallLogService.CALL_TYPE_REVIEW, null))
        .willReturn("call-4");
    // 같은 일기를 세 번 생성한 뒤의 네 번째 요청 — 일기 행은 하나뿐이지만 호출은 4건이다
    given(aiCallLogService.countTodayUsage("user-1", AiCallLogService.CALL_TYPE_REVIEW)).willReturn(4L);

    assertThatThrownBy(() -> diaryService.generateAiResult("user-1", "diary-1", "PERSONA"))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.AI_DAILY_LIMIT_EXCEEDED.getCode());

    verify(diaryAiAsyncService, never()).generateAsync(anyString(), anyString(), anyString(), anyString(), anyString());
  }

  @Test
  void 한도를_넘겨_거절된_선점은_되돌린다() {
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(ownDiary()));
    given(adConfigService.getVal("AI_DAILY_LIMIT")).willReturn("3");
    given(aiCallLogService.reserve(anyString(), anyString(), anyString(), any())).willReturn("call-9");
    given(aiCallLogService.countTodayUsage("user-1", AiCallLogService.CALL_TYPE_REVIEW)).willReturn(9L);

    assertThatThrownBy(() -> diaryService.generateAiResult("user-1", "diary-1", "PERSONA"))
        .isInstanceOf(CustomException.class);

    // 되돌리지 않으면 거절된 요청이 그대로 한도를 갉아먹는다
    verify(aiCallLogService).cancel("call-9");
  }

  @Test
  void 한도_안이면_선점한_호출_ID_로_비동기_생성을_넘긴다() {
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(ownDiary()));
    given(adConfigService.getVal("AI_DAILY_LIMIT")).willReturn("10");
    given(aiCallLogService.reserve("user-1", "diary-1", AiCallLogService.CALL_TYPE_REVIEW, null))
        .willReturn("call-1");
    given(aiCallLogService.countTodayUsage("user-1", AiCallLogService.CALL_TYPE_REVIEW)).willReturn(1L);
    stubResponseLoad();

    diaryService.generateAiResult("user-1", "diary-1", "PERSONA");

    verify(aiCallLogService, never()).cancel(anyString());
    verify(diaryAiAsyncService).generateAsync("diary-1", "user-1", "PERSONA", "본문", "call-1");
  }

  @Test
  void 자리를_먼저_잡은_뒤에_센다() {
    given(diaryRepository.findById("diary-1")).willReturn(Optional.of(ownDiary()));
    given(adConfigService.getVal("AI_DAILY_LIMIT")).willReturn("10");
    given(aiCallLogService.reserve(anyString(), anyString(), anyString(), any())).willReturn("call-1");
    given(aiCallLogService.countTodayUsage(anyString(), anyString())).willReturn(1L);
    stubResponseLoad();

    diaryService.generateAiResult("user-1", "diary-1", "PERSONA");

    // 세고 나서 잡으면 그 사이에 들어온 동시 요청이 같은 자리를 본다
    var order = org.mockito.Mockito.inOrder(aiCallLogService);
    order.verify(aiCallLogService).reserve(anyString(), anyString(), anyString(), any());
    order.verify(aiCallLogService).countTodayUsage(anyString(), anyString());
  }

  @Test
  void 남은_횟수는_일기_수가_아니라_호출_수에서_뺀다() {
    given(adConfigService.getVal("AI_DAILY_LIMIT")).willReturn("10");
    given(aiCallLogService.countTodayUsage("user-1", AiCallLogService.CALL_TYPE_REVIEW)).willReturn(7L);

    AiUsageResponse usage = diaryService.getAiUsage("user-1");

    assertThat(usage.used()).isEqualTo(7L);
    assertThat(usage.remaining()).isEqualTo(3L);
  }
}
