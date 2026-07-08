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

  @Test
  void 오늘_일기_없는_사용자에게_FCM_발송() {
    Member member = Member.builder()
        .id("U001").loginId("test@test.com").nickNm("테스트").build();
    given(memberRepository.findAllByDelYn("N")).willReturn(List.of(member));
    given(diaryRepository.existsByUserIdAndRegisterDateAndDelYn(
        eq("test@test.com"), any(LocalDate.class), eq("N"))).willReturn(false);
    given(notificationSettingRepository.findById("U001")).willReturn(java.util.Optional.empty());

    scheduler.sendDailyReminder();

    verify(fcmService).sendToUser(eq("test@test.com"), anyString(), anyString());
  }

  @Test
  void 오늘_일기_있는_사용자는_건너뜀() {
    Member member = Member.builder()
        .id("U002").loginId("wrote@test.com").nickNm("작성자").build();
    given(memberRepository.findAllByDelYn("N")).willReturn(List.of(member));
    given(diaryRepository.existsByUserIdAndRegisterDateAndDelYn(
        eq("wrote@test.com"), any(LocalDate.class), eq("N"))).willReturn(true);

    scheduler.sendDailyReminder();

    verifyNoInteractions(fcmService);
  }

  @Test
  void REMIND_비활성_사용자는_건너뜀() {
    Member member = Member.builder()
        .id("U003").loginId("muted@test.com").nickNm("알림끔").build();
    NotificationSetting setting = NotificationSetting.builder()
        .userId("U003").allEnabled(true).disabledTypes("REMIND").build();
    given(memberRepository.findAllByDelYn("N")).willReturn(List.of(member));
    given(diaryRepository.existsByUserIdAndRegisterDateAndDelYn(
        eq("muted@test.com"), any(LocalDate.class), eq("N"))).willReturn(false);
    given(notificationSettingRepository.findById("U003")).willReturn(Optional.of(setting));

    scheduler.sendDailyReminder();

    verifyNoInteractions(fcmService);
  }
}
