package com.diaply.notification.service;

import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.common.util.IdGenerator;
import com.diaply.diary.entity.Diary;
import com.diaply.diary.repository.DiaryRepository;
import com.diaply.fcm.service.FcmService;
import com.diaply.group.entity.GroupMember;
import com.diaply.group.repository.GroupMemberRepository;
import com.diaply.notification.dto.NotificationResponse;
import com.diaply.notification.entity.Notification;
import com.diaply.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationServiceImpl implements NotificationService {

  private final NotificationRepository notificationRepository;
  private final GroupMemberRepository groupMemberRepository;
  private final DiaryRepository diaryRepository;
  private final FcmService fcmService;

  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void create(String userId, String typeId, String groupId, String diaryId, String content) {
    notificationRepository.save(Notification.builder()
        .id(IdGenerator.generate())
        .userId(userId)
        .typeId(typeId)
        .groupId(groupId)
        .diaryId(diaryId)
        .content(content)
        .build());
  }

  @Override
  @Transactional
  public void pokeGroup(String senderId, String groupId) {
    List<GroupMember> members = groupMemberRepository.findByIdGroupIdAndDelYn(groupId, "N");
    Set<String> todayWriters = diaryRepository
        .findByGroupIdAndRegisterDateAndDelYn(groupId, LocalDate.now(), "N")
        .stream().map(Diary::getUserId).collect(Collectors.toSet());

    for (GroupMember gm : members) {
      if (!gm.getUserId().equals(senderId) && !todayWriters.contains(gm.getUserId())) {
        String content = "콕! 오늘 일기 아직 안 썼어요 ✏️";
        notificationRepository.save(Notification.builder()
            .id(IdGenerator.generate())
            .userId(gm.getUserId())
            .typeId("POKE")
            .groupId(groupId)
            .content(content)
            .build());
        fcmService.sendToUser(gm.getUserId(), "오늘의기록", content);
      }
    }
  }

  @Override
  public List<NotificationResponse> getMyNotifications(String userId) {
    return notificationRepository.findByUserIdOrderByRegisterDateDesc(userId).stream()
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
}
