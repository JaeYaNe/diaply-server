package com.diaply.group.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class GroupMemberId implements Serializable {

  @Column(name = "group_id", length = 20)
  private String groupId;

  @Column(name = "user_id", length = 20)
  private String userId;
}
