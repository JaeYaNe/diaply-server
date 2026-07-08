package com.diaply.notification.dto;

import com.diaply.notification.entity.Notification;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class NotificationResponse {

  private String noticeId;
  private String typeId;
  private String groupId;
  private String diaryId;
  private String content;
  private boolean read;
  @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
  private LocalDateTime registerDate;

  public static NotificationResponse from(Notification n) {
    return NotificationResponse.builder()
        .noticeId(n.getId())
        .typeId(n.getTypeId() != null ? n.getTypeId().trim() : null)
        .groupId(n.getGroupId())
        .diaryId(n.getDiaryId())
        .content(n.getContent())
        .read("Y".equals(n.getReadYn()))
        .registerDate(n.getRegisterDate())
        .build();
  }
}
