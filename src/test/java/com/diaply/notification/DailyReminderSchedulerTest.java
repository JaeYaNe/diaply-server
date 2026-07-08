package com.diaply.notification;

import com.diaply.diary.repository.DiaryRepository;
import com.diaply.fcm.service.FcmService;
import com.diaply.member.entity.Member;
import com.diaply.member.repository.MemberRepository;
import com.diaply.notification.entity.NotificationSetting;
import com.diaply.notification.repository.NotificationSettingRepository;
import com.diaply.notification.scheduler.DailyReminderScheduler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DailyReminderSchedulerTest {

  @Mock MemberRepository memberRepository;
  @Mock DiaryRepository diaryRepository;
  @Mock NotificationSettingRepository notificationSettingRepository;
  @Mock FcmService fcmService;

  @InjectMocks
  DailyReminderScheduler scheduler;

  private Member member(String id, String loginId) {
    return Member.builder().id(id).loginId(loginId).nickNm("테스트").build();
  }

  @Test
  void 설정_없는_회원은_기본_22시_버킷에_발송() {
    given(memberRepository.findAllByDelYn("N")).willReturn(List.of(member("U001", "user1")));
    given(notificationSettingRepository.findById("U001")).willReturn(Optional.empty());
    given(diaryRepository.existsByUserIdAndRegisterDateAndDelYn(
        eq("user1"), any(LocalDate.class), eq("N"))).willReturn(false);

    scheduler.sendReminders(LocalTime.of(22, 0));

    verify(fcmService).sendToUser(eq("user1"), anyString(), anyString());
  }

  @Test
  void 설정_없는_회원은_22시_외_버킷에서_미발송() {
    given(memberRepository.findAllByDelYn("N")).willReturn(List.of(member("U001", "user1")));
    given(notificationSettingRepository.findById("U001")).willReturn(Optional.empty());

    scheduler.sendReminders(LocalTime.of(21, 50));

    verifyNoInteractions(fcmService);
  }

  @Test
  void 커스텀_시각_회원은_해당_버킷에만_발송() {
    NotificationSetting setting = NotificationSetting.builder()
        .userId("U002").remindTime(LocalTime.of(8, 30)).build();
    given(memberRepository.findAllByDelYn("N")).willReturn(List.of(member("U002", "user2")));
    given(notificationSettingRepository.findById("U002")).willReturn(Optional.of(setting));
    given(diaryRepository.existsByUserIdAndRegisterDateAndDelYn(
        eq("user2"), any(LocalDate.class), eq("N"))).willReturn(false);

    scheduler.sendReminders(LocalTime.of(8, 30));
    verify(fcmService).sendToUser(eq("user2"), anyString(), anyString());

    scheduler.sendReminders(LocalTime.of(22, 0));
    verifyNoMoreInteractions(fcmService);
  }

  @Test
  void 오늘_일기_있는_사용자는_건너뜀() {
    given(memberRepository.findAllByDelYn("N")).willReturn(List.of(member("U003", "wrote")));
    given(notificationSettingRepository.findById("U003")).willReturn(Optional.empty());
    given(diaryRepository.existsByUserIdAndRegisterDateAndDelYn(
        eq("wrote"), any(LocalDate.class), eq("N"))).willReturn(true);

    scheduler.sendReminders(LocalTime.of(22, 0));

    verifyNoInteractions(fcmService);
  }

  @Test
  void REMIND_비활성_사용자는_건너뜀() {
    NotificationSetting setting = NotificationSetting.builder()
        .userId("U004").allEnabled(true).disabledTypes("REMIND").build();
    given(memberRepository.findAllByDelYn("N")).willReturn(List.of(member("U004", "muted")));
    given(notificationSettingRepository.findById("U004")).willReturn(Optional.of(setting));

    scheduler.sendReminders(LocalTime.of(22, 0));

    verifyNoInteractions(fcmService);
  }
}
