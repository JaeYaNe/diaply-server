package com.diaply.notification.scheduler;

import com.diaply.diary.repository.DiaryRepository;
import com.diaply.fcm.service.FcmService;
import com.diaply.member.entity.Member;
import com.diaply.member.repository.MemberRepository;
import com.diaply.notification.entity.NotificationSetting;
import com.diaply.notification.repository.NotificationSettingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DailyReminderScheduler {

  static final LocalTime DEFAULT_REMIND_TIME = LocalTime.of(22, 0);
  private static final ZoneId KST = ZoneId.of("Asia/Seoul");

  private final MemberRepository memberRepository;
  private final DiaryRepository diaryRepository;
  private final NotificationSettingRepository notificationSettingRepository;
  private final FcmService fcmService;

  @Scheduled(cron = "0 */10 * * * *", zone = "Asia/Seoul")
  public void sendDailyReminder() {
    LocalTime now = LocalTime.now(KST);
    sendReminders(LocalTime.of(now.getHour(), (now.getMinute() / 10) * 10));
  }

  public void sendReminders(LocalTime bucket) {
    List<Member> members = memberRepository.findAllByDelYn("N");
    LocalDate today = LocalDate.now(KST);
    int sent = 0, skipped = 0, failed = 0;

    for (Member member : members) {
      try {
        NotificationSetting setting = notificationSettingRepository.findById(member.getId()).orElse(null);
        LocalTime remindTime = setting != null ? setting.getRemindTime() : DEFAULT_REMIND_TIME;
        if (!bucket.equals(remindTime)) {
          continue;
        }
        if (setting != null && (!setting.isAllEnabled() || !setting.isTypeEnabled("REMIND"))) {
          skipped++;
          continue;
        }
        String userId = member.getLoginId();
        if (diaryRepository.existsByUserIdAndRegisterDateAndDelYn(userId, today, "N")) {
          skipped++;
          continue;
        }
        fcmService.sendToUser(userId, "오늘의기록", "오늘의 기록, 아직 안 남겼어요");
        sent++;
      } catch (Exception e) {
        log.warn("[DailyReminder] 발송 실패 - loginId: {}", member.getLoginId(), e);
        failed++;
      }
    }
    if (sent > 0 || skipped > 0 || failed > 0) {
      log.info("[DailyReminder] {} 버킷 발송 완료 - 성공: {}, 건너뜀: {}, 실패: {}", bucket, sent, skipped, failed);
    }
  }
}
