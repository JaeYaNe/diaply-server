package com.diaply.group.entity;

import com.diaply.common.entity.BaseEntity;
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

  @Column(name = "file_id", length = 20)
  private String fileId;

  @Column(name = "group_icon", length = 10)
  private String groupIcon;

  @Column(name = "created_by", length = 20)
  private String createdBy;

  public void regenerateJoinCode(String newCode) { this.joinCode = newCode; }
  public void updateName(String name) { this.groupNm = name; }
  public void updateIcon(String icon) { this.groupIcon = icon; this.fileId = null; }
  public void updateImageFile(String fileId) { this.fileId = fileId; this.groupIcon = null; }
}
