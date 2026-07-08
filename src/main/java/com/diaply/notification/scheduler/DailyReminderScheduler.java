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
import java.time.ZoneId;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DailyReminderScheduler {

  private final MemberRepository memberRepository;
  private final DiaryRepository diaryRepository;
  private final NotificationSettingRepository notificationSettingRepository;
  private final FcmService fcmService;

  @Scheduled(cron = "0 0 22 * * *", zone = "Asia/Seoul")
  public void sendDailyReminder() {
    List<Member> members = memberRepository.findAllByDelYn("N");
    LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
    int sent = 0, skipped = 0, failed = 0;

    for (Member member : members) {
      try {
        String userId = member.getLoginId();
        if (diaryRepository.existsByUserIdAndRegisterDateAndDelYn(userId, today, "N")) {
          skipped++;
          continue;
        }
        NotificationSetting setting = notificationSettingRepository.findById(member.getId()).orElse(null);
        if (setting != null) {
          if (!setting.isAllEnabled() || !setting.isTypeEnabled("REMIND")) {
            skipped++;
            continue;
          }
        }
        fcmService.sendToUser(userId, "오늘의기록", "오늘의 기록, 아직 안 남겼어요");
        sent++;
      } catch (Exception e) {
        log.warn("[DailyReminder] 발송 실패 - loginId: {}", member.getLoginId(), e);
        failed++;
      }
    }
    log.info("[DailyReminder] 발송 완료 - 성공: {}, 건너뜀: {}, 실패: {}", sent, skipped, failed);
  }
}
