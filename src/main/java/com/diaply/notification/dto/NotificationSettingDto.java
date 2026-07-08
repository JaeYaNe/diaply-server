package com.diaply.notification.dto;

import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.notification.entity.NotificationSetting;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationSettingDto {

  private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

  private boolean allEnabled;
  private List<String> disabledTypes;
  private String remindTime;

  public static NotificationSettingDto from(NotificationSetting s) {
    return NotificationSettingDto.builder()
        .allEnabled(s.isAllEnabled())
        .disabledTypes(s.getDisabledTypeList())
        .remindTime(s.getRemindTime().format(HH_MM))
        .build();
  }

  public static NotificationSettingDto defaultEnabled() {
    return NotificationSettingDto.builder()
        .allEnabled(true)
        .disabledTypes(Collections.emptyList())
        .remindTime("22:00")
        .build();
  }

  /** "HH:mm" 문자열을 10분 단위 LocalTime으로 파싱. 형식·단위 위반 시 400. null이면 null(기존값 유지). */
  public LocalTime parseRemindTime() {
    if (remindTime == null || remindTime.isBlank()) return null;
    LocalTime parsed;
    try {
      parsed = LocalTime.parse(remindTime, HH_MM);
    } catch (DateTimeParseException e) {
      throw new CustomException(ErrorCode.INVALID_INPUT);
    }
    if (parsed.getMinute() % 10 != 0) {
      throw new CustomException(ErrorCode.INVALID_INPUT);
    }
    return parsed;
  }
}
