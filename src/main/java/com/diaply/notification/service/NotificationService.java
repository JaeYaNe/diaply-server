package com.diaply.notification.service;

import com.diaply.notification.dto.NotificationResponse;
import com.diaply.notification.dto.NotificationSettingDto;

import java.util.List;

public interface NotificationService {

  void create(String userId, String typeId, String groupId, String diaryId, String content);

  void pokeGroup(String senderId, String groupId);

  void notifyDiary(String senderId, String groupId, String diaryId);

  List<NotificationResponse> getMyNotifications(String userId, int page, int size);

  long countUnread(String userId);

  void markAsRead(String userId, String noticeId);

  void markAllAsRead(String userId);

  NotificationSettingDto getSettings(String userId);

  NotificationSettingDto updateSettings(String userId, NotificationSettingDto dto);
}
