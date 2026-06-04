package com.reday.notification.service;

import com.reday.notification.dto.NotificationResponse;

import java.util.List;

public interface NotificationService {

  void create(String userId, String typeId, String groupId, String diaryId, String content);

  void pokeGroup(String senderId, String groupId);

  List<NotificationResponse> getMyNotifications(String userId);

  long countUnread(String userId);

  void markAsRead(String userId, String noticeId);

  void markAllAsRead(String userId);
}
