package com.diaply.file.entity;

import com.diaply.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_file_grp")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class FileGroup extends BaseEntity {

  @Id
  @Column(name = "file_grp_id", length = 20)
  private String id;
}
