package com.diaply.credit.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_credit_history")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditHistory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "user_id", nullable = false)
  private String userId;

  @Column(name = "amount", nullable = false)
  private long amount;

  @Column(name = "reason", nullable = false, length = 50)
  private String reason;

  @Column(name = "ref_id", length = 36)
  private String refId;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @PrePersist
  void prePersist() {
    this.createdAt = LocalDateTime.now();
  }
}
