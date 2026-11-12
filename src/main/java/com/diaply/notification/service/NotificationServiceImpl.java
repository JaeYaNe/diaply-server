package com.diaply.notification.service;

import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.common.util.IdGenerator;
import com.diaply.diary.entity.Diary;
import com.diaply.diary.repository.DiaryRepository;
import com.diaply.fcm.service.FcmService;
import com.diaply.group.entity.GroupMember;
import com.diaply.group.repository.GroupMemberRepository;
import com.diaply.member.entity.Member;
import com.diaply.member.repository.MemberRepository;
import com.diaply.notification.dto.NotificationResponse;
import com.diaply.notification.dto.NotificationSettingDto;
import com.diaply.notification.entity.Notification;
import com.diaply.notification.entity.NotificationSetting;
import com.diaply.notification.repository.NotificationRepository;
import com.diaply.notification.repository.NotificationSettingRepository;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.PageRequest;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationServiceImpl implements NotificationService {

  private final NotificationRepository notificationRepository;
  private final NotificationSettingRepository notificationSettingRepository;
  private final GroupMemberRepository groupMemberRepository;
  private final DiaryRepository diaryRepository;
  private final MemberRepository memberRepository;
  private final FcmService fcmService;

  // shortcut: 서버 메모리라 재시작하면 초기화된다. API 인스턴스가 2대 이상이면 DB 로 옮긴다.
  private final Cache<String, Boolean> pokedToday = Caffeine.newBuilder()
      .expireAfterWrite(Duration.ofDays(1))
      .maximumSize(10_000)
      .build();

  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void create(String userId, String typeId, String groupId, String diaryId, String content) {
    if (!isEnabled(userId, typeId)) return;
    notificationRepository.save(Notification.builder()
        .id(IdGenerator.generate())
        .userId(userId)
        .typeId(typeId)
        .groupId(groupId)
        .diaryId(diaryId)
        .content(content)
        .build());
    try {
      fcmService.sendToUser(userId, "오늘의기록", content);
    } catch (Exception e) {
      log.warn("FCM 발송 실패 (알림은 저장됨): {}", e.getMessage());
    }
  }

  private boolean isEnabled(String userId, String typeId) {
    return notificationSettingRepository.findById(userId)
        .map(s -> s.isTypeEnabled(typeId))
        .orElse(true);
  }

  @Override
  @Transactional
  public void pokeGroup(String senderId, String groupId) {
    if (!groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn(groupId, senderId, "N")) {
      throw new CustomException(ErrorCode.GROUP_ACCESS_DENIED);
    }
    // 보낸 사람·그룹마다 하루 1회. 반복 클릭이 멤버마다 푸시를 그만큼 보낸다.
    String key = senderId + ":" + groupId + ":" + LocalDate.now();
    if (pokedToday.asMap().putIfAbsent(key, Boolean.TRUE) != null) {
      throw new CustomException(ErrorCode.POKE_ALREADY_SENT);
    }

    String senderNick = getNickNm(senderId);
    String content = senderNick + "님이 콕 찔렀습니다. ✏️";

    List<GroupMember> members = groupMemberRepository.findByIdGroupIdAndDelYn(groupId, "N");
    Set<String> todayWriters = diaryRepository
        .findByGroupIdAndRegisterDateAndDelYn(groupId, LocalDate.now(), "N")
        .stream().map(Diary::getUserId).collect(Collectors.toSet());

    for (GroupMember gm : members) {
      String recipientId = gm.getUserId();
      if (!recipientId.equals(senderId) && !todayWriters.contains(recipientId) && isEnabled(recipientId, "POKE")) {
        notificationRepository.save(Notification.builder()
            .id(IdGenerator.generate())
            .userId(recipientId)
            .typeId("POKE")
            .groupId(groupId)
            .content(content)
            .build());
        try {
          fcmService.sendToUser(recipientId, "오늘의기록", content);
        } catch (Exception e) {
          log.warn("FCM 발송 실패: {}", e.getMessage());
        }
      }
    }
  }

  @Override
  @Transactional
  public void notifyDiary(String senderId, String groupId, String diaryId) {
    if (groupId == null) return;
    String senderNick = getNickNm(senderId);
    String content = senderNick + "님이 일기를 올렸습니다. 📔";

    List<GroupMember> members = groupMemberRepository.findByIdGroupIdAndDelYn(groupId, "N");
    for (GroupMember gm : members) {
      String recipientId = gm.getUserId();
      if (!recipientId.equals(senderId) && isEnabled(recipientId, "DIARY")) {
        notificationRepository.save(Notification.builder()
            .id(IdGenerator.generate())
            .userId(recipientId)
            .typeId("DIARY")
            .groupId(groupId)
            .diaryId(diaryId)
            .content(content)
            .build());
        try {
          fcmService.sendToUser(recipientId, "오늘의기록", content);
        } catch (Exception e) {
          log.warn("FCM 발송 실패: {}", e.getMessage());
        }
      }
    }
  }

  @Override
  public List<NotificationResponse> getMyNotifications(String userId, int page, int size) {
    return notificationRepository
        .findByUserIdOrderByRegisterDateDesc(userId, PageRequest.of(page, size))
        .stream()
        .map(NotificationResponse::from)
        .collect(Collectors.toList());
  }

  @Override
  public long countUnread(String userId) {
    return notificationRepository.countByUserIdAndReadYn(userId, "N");
  }

  @Override
  @Transactional
  public void markAsRead(String userId, String noticeId) {
    Notification notification = notificationRepository.findById(noticeId)
        .orElseThrow(() -> new CustomException(ErrorCode.NOTIFICATION_NOT_FOUND));
    if (!notification.getUserId().equals(userId)) {
      throw new CustomException(ErrorCode.NOTIFICATION_ACCESS_DENIED);
    }
    notification.markAsRead();
  }

  @Override
  @Transactional
  public void markAllAsRead(String userId) {
    notificationRepository.markAllAsRead(userId);
  }

  @Override
  public NotificationSettingDto getSettings(String userId) {
    return notificationSettingRepository.findById(userId)
        .map(NotificationSettingDto::from)
        .orElse(NotificationSettingDto.defaultEnabled());
  }

  @Override
  @Transactional
  public NotificationSettingDto updateSettings(String userId, NotificationSettingDto dto) {
    NotificationSetting setting = notificationSettingRepository.findById(userId)
        .orElseGet(() -> NotificationSetting.builder().userId(userId).build());
    setting.update(dto.isAllEnabled(), dto.getDisabledTypes(), dto.parseRemindTime());
    return NotificationSettingDto.from(notificationSettingRepository.save(setting));
  }

  private String getNickNm(String userId) {
    return memberRepository.findById(userId)
        .map(Member::getNickNm)
        .orElse("누군가");
  }
}
