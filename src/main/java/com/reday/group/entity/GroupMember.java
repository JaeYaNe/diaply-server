package com.reday.group.entity;

import com.reday.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "tb_group_member",
    uniqueConstraints = @UniqueConstraint(name = "uq_group_member", columnNames = {"group_id", "user_id"})
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class GroupMember extends BaseEntity {

  @Id
  @Column(name = "group_id", length = 20)
  private String groupId;

  @Column(name = "user_id", nullable = false, length = 20)
  private String userId;
}
