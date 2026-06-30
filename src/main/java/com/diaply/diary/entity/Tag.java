package com.diaply.diary.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_tag")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class Tag {

  @Id
  @Column(name = "tag_id", length = 20)
  private String id;

  @Column(name = "tag_nm", length = 50, nullable = false, unique = true)
  private String tagNm;
}
