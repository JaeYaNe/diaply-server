package com.diaply.notification.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "tb_notice_setting")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class NotificationSetting {

  @Id
  @Column(name = "user_id", length = 20)
  private String userId;

  @Builder.Default
  @Column(name = "all_enabled", nullable = false)
  private boolean allEnabled = true;

  @Builder.Default
  @Column(name = "disabled_types", length = 200, nullable = false)
  private String disabledTypes = "";

  public List<String> getDisabledTypeList() {
    if (disabledTypes == null || disabledTypes.isBlank()) return Collections.emptyList();
    return Arrays.asList(disabledTypes.split(","));
  }

  public boolean isTypeEnabled(String typeId) {
    return allEnabled && !getDisabledTypeList().contains(typeId);
  }

  public void update(boolean allEnabled, List<String> disabledTypeList) {
    this.allEnabled = allEnabled;
    this.disabledTypes = disabledTypeList == null ? "" : String.join(",", disabledTypeList);
  }
}
