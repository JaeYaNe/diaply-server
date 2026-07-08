package com.diaply.notification.dto;

import com.diaply.notification.entity.NotificationSetting;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationSettingDto {

  private boolean allEnabled;
  private List<String> disabledTypes;

  public static NotificationSettingDto from(NotificationSetting s) {
    return NotificationSettingDto.builder()
        .allEnabled(s.isAllEnabled())
        .disabledTypes(s.getDisabledTypeList())
        .build();
  }

  public static NotificationSettingDto defaultEnabled() {
    return NotificationSettingDto.builder()
        .allEnabled(true)
        .disabledTypes(Collections.emptyList())
        .build();
  }
}
