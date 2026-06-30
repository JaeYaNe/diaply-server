package com.diaply.group.entity;

import com.diaply.common.entity.BaseEntity;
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

  @EmbeddedId
  private GroupMemberId id;

  @Column(name = "role", length = 10, nullable = false)
  @Builder.Default
  private String role = "MEMBER";

  public String getGroupId() { return id.getGroupId(); }
  public String getUserId()  { return id.getUserId(); }
  public void updateRole(String role) { this.role = role; }
}
