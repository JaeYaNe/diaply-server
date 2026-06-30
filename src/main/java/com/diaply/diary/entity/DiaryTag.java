package com.diaply.diary.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;

@Entity
@Table(name = "tb_diary_tag")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class DiaryTag {

  @EmbeddedId
  private DiaryTagId id;

  @CreatedDate
  @Column(name = "register_date", updatable = false)
  private LocalDate registerDate;
}
