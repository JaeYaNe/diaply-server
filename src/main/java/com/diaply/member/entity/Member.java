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

  /**
   * 탈퇴 처리. 개인정보를 지우고 식별자를 되돌릴 수 없게 바꾼다.
   *
   * <p>tb_user 는 login_id 뿐 아니라 <b>nick_nm 에도 UNIQUE 제약(uq_user_nick)</b>이 있다.
   * 닉네임을 상수로 덮으면 두 번째 탈퇴부터 제약 위반으로 실패하므로, 로그인 ID 와 같은
   * 해시에서 꼬리를 떼어 붙인다. 사람이 읽을 때는 여전히 탈퇴 계정으로 알아볼 수 있다.
   */
  public void anonymize() {
    try {
      java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
      byte[] bytes = md.digest((this.loginId + this.id).getBytes(java.nio.charset.StandardCharsets.UTF_8));
      StringBuilder sb = new StringBuilder("deleted_");
      for (byte b : bytes) sb.append(String.format("%02x", b));
      String hashed = sb.toString();
      this.loginId = hashed.substring(0, 36);
      // "탈퇴한 사용자_" + 해시 8자리. nick_nm 은 varchar(50) 이라 여유가 충분하다.
      this.nickNm = "탈퇴한 사용자_" + hashed.substring(8, 16);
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
