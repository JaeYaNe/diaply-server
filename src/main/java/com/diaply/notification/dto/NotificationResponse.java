package com.diaply.notification.dto;

import com.diaply.notification.entity.Notification;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class NotificationResponse {

  private String noticeId;
  private String typeId;
  private String groupId;
  private String diaryId;
  private String content;
  private boolean read;
  private LocalDate registerDate;

  public static NotificationResponse from(Notification n) {
    return NotificationResponse.builder()
        .noticeId(n.getId())
        .typeId(n.getTypeId())
        .groupId(n.getGroupId())
        .diaryId(n.getDiaryId())
        .content(n.getContent())
        .read("Y".equals(n.getReadYn()))
        .registerDate(n.getRegisterDate())
        .build();
  }
}
