package com.diaply.ad.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_ad_config")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AdConfig {

  @Id
  @Column(name = "config_key", length = 50)
  private String configKey;

  @Column(name = "config_val", nullable = false, length = 200)
  private String configVal;

  @Column(name = "config_nm", nullable = false, length = 100)
  private String configNm;

  @Column(name = "upd_dt")
  private LocalDateTime updDt;

  @PrePersist @PreUpdate
  void touch() { this.updDt = LocalDateTime.now(); }
}
