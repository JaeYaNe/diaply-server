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

  @Column(name = "profile", length = 20)
  private String profile;

  @Column(name = "nick_nm", nullable = false, length = 50)
  private String nickNm;

  @Column(name = "service_type", length = 1)
  @Builder.Default
  private String serviceType = "N";

  @Column(name = "authon", length = 1, nullable = false)
  @Builder.Default
  private String authon = "N";

  public void updateNickname(String nickNm) { this.nickNm = nickNm; }
  public void updatePw(String encodedPw)    { this.pw = encodedPw; }
  public void updateProfile(String fileGrpId) { this.profile = fileGrpId; }
}
