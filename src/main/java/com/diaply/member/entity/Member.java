package com.diaply.member.entity;

import com.diaply.common.entity.BaseEntity;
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

  @Column(name = "email", length = 100)
  private String email;

  @Column(name = "social_profile_url", length = 500)
  private String socialProfileUrl;

  @Column(name = "update_date")
  private java.time.LocalDate updateDate;

  public void updateSocialProfile(String email, String socialProfileUrl) {
    this.email = email;
    this.socialProfileUrl = socialProfileUrl;
    this.updateDate = java.time.LocalDate.now();
  }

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

  public void anonymize() {
    try {
      java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
      byte[] bytes = md.digest((this.loginId + this.id).getBytes(java.nio.charset.StandardCharsets.UTF_8));
      StringBuilder sb = new StringBuilder("deleted_");
      for (byte b : bytes) sb.append(String.format("%02x", b));
      this.loginId = sb.toString().substring(0, 36);
      this.nickNm = "탈퇴한 사용자";
      this.email = null;
      this.socialProfileUrl = null;
      this.fileId = null;
      this.profileIcon = null;
      this.updateDate = java.time.LocalDate.now();
      delete();
    } catch (java.security.NoSuchAlgorithmException e) {
      throw new RuntimeException("SHA-256 unavailable", e);
    }
  }
}
