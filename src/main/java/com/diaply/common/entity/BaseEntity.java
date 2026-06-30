package com.diaply.common.entity;

import jakarta.persistence.*;
import lombok.Getter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;

@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

  @CreatedDate
  @Column(name = "register_date", updatable = false)
  private LocalDate registerDate;

  @Column(name = "del_yn", length = 1, nullable = false)
  private String delYn = "N";

  public void delete() {
    this.delYn = "Y";
  }
}
