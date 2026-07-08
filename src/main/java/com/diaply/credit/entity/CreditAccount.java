package com.diaply.credit.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_credit_account")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditAccount {

  @Id
  @Column(name = "user_id")
  private String userId;

  @Column(name = "balance", nullable = false)
  private long balance;

  @Column(name = "total_earned", nullable = false)
  private long totalEarned;

  @Column(name = "streak_days", nullable = false)
  private int streakDays;

  @Column(name = "last_earn_dt")
  private LocalDate lastEarnDt;

  @Column(name = "upd_dt")
  private LocalDateTime updDt;

  @PrePersist
  @PreUpdate
  void touch() {
    this.updDt = LocalDateTime.now();
  }
}
