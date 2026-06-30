package com.diaply.file.entity;

import com.diaply.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "tb_file")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class FileInfo extends BaseEntity {

  @Id
  @Column(name = "file_id", length = 20)
  private String id;

  @Column(name = "file_grp_id", nullable = false, length = 20)
  private String fileGrpId;

  @Column(name = "file_nm", nullable = false, length = 255)
  private String fileNm;

  @Column(name = "type", length = 20)
  private String type;

  @Column(name = "size", precision = 20, scale = 0)
  private BigDecimal size;
}
