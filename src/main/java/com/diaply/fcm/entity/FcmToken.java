package com.diaply.fcm.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;

@Entity
@Table(
    name = "tb_fcm_token",
    indexes = @Index(name = "idx_fcm_token_user", columnList = "user_id")
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class FcmToken {

  @Id
  @Column(name = "token_id", length = 20)
  private String id;

  @Column(name = "user_id", nullable = false, length = 20)
  private String userId;

  @Column(name = "token", nullable = false, columnDefinition = "TEXT")
  private String token;

  @Builder.Default
  @Column(name = "platform", nullable = false, length = 10)
  private String platform = "WEB";

  @CreatedDate
  @Column(name = "register_date", updatable = false)
  private LocalDate registerDate;
}
