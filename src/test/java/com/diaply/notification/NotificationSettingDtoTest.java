package com.diaply.notification;

import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.notification.dto.NotificationSettingDto;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NotificationSettingDtoTest {

  private NotificationSettingDto dto(String remindTime) {
    return NotificationSettingDto.builder()
        .allEnabled(true)
        .disabledTypes(List.of())
        .remindTime(remindTime)
        .build();
  }

  @Test
  void 정상_10분_단위_시각은_파싱된다() {
    assertThat(dto("08:30").parseRemindTime()).isEqualTo(LocalTime.of(8, 30));
    assertThat(dto("22:00").parseRemindTime()).isEqualTo(LocalTime.of(22, 0));
    assertThat(dto("23:50").parseRemindTime()).isEqualTo(LocalTime.of(23, 50));
  }

  @Test
  void null이나_빈_값은_null_반환_기존값_유지() {
    assertThat(dto(null).parseRemindTime()).isNull();
    assertThat(dto("").parseRemindTime()).isNull();
  }

  @Test
  void 십분_단위가_아니면_400() {
    assertThatThrownBy(() -> dto("22:05").parseRemindTime())
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.INVALID_INPUT.getCode());
  }

  @Test
  void 형식이_틀리면_400() {
    assertThatThrownBy(() -> dto("25:00").parseRemindTime()).isInstanceOf(CustomException.class);
    assertThatThrownBy(() -> dto("abc").parseRemindTime()).isInstanceOf(CustomException.class);
  }
}
