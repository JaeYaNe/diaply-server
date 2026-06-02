package com.reday.member.entity;

import com.reday.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_user")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class Member extends BaseEntity {

  @Id
  @Column(name = "user_id", length = 20)
  private String id;

  @Column(name = "id", nullable = false, unique = true, length = 50)
  private String loginId;

  @Column(name = "pw", length = 255)
  private String pw;

  @Column(name = "file_id", length = 20)
  private String fileId;

  @Column(name = "profile_icon", length = 10)
  private String profileIcon;

  @Column(name = "nick_nm", nullable = false, length = 50)
  private String nickNm;

  @Column(name = "service_type", length = 1)
  @Builder.Default
  private String serviceType = "N";

  @Column(name = "authon", length = 1, nullable = false)
  @Builder.Default
  private String authon = "U";

  @Column(name = "update_date")
  private java.time.LocalDate updateDate;

  public void updateNickname(String nickNm) {
    this.nickNm = nickNm;
    this.updateDate = java.time.LocalDate.now();
  }
  public void updatePw(String encodedPw) {
    this.pw = encodedPw;
    this.updateDate = java.time.LocalDate.now();
  }
  public void updateProfile(String fileId, String profileIcon) {
    this.fileId = fileId;
    this.profileIcon = profileIcon;
    this.updateDate = java.time.LocalDate.now();
  }
}
