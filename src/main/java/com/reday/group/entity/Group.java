package com.reday.group.entity;

import com.reday.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_group")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class Group extends BaseEntity {

  @Id
  @Column(name = "group_id", length = 20)
  private String id;

  @Column(name = "group_nm", nullable = false, length = 50)
  private String groupNm;

  @Column(name = "join_code", nullable = false, unique = true, length = 6)
  private String joinCode;

  public void regenerateJoinCode(String newCode) { this.joinCode = newCode; }
}
