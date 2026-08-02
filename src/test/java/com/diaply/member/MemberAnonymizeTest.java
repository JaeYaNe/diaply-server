package com.diaply.member;

import com.diaply.member.entity.Member;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 회원 탈퇴 시 개인정보를 지우고 식별자를 익명화한다.
 *
 * <p>tb_user 에는 loginId 뿐 아니라 <b>nick_nm 에도 UNIQUE 제약(uq_user_nick)</b>이 있다.
 * 예전 구현은 닉네임을 "탈퇴한 사용자" 상수로 덮어써서, 두 번째 탈퇴부터
 * DataIntegrityViolationException 으로 500 이 났다. 즉 운영에서 탈퇴가 사실상 막혀 있었다.
 */
class MemberAnonymizeTest {

  private Member member(String userId, String loginId, String nick) {
    return Member.builder()
        .id(userId)
        .loginId(loginId)
        .nickNm(nick)
        .email("a@b.com")
        .socialProfileUrl("https://social/p.jpg")
        .fileId("file-1")
        .profileIcon("🐼")
        .build();
  }

  @Test
  void 서로_다른_회원은_익명화_후에도_닉네임이_겹치지_않는다() {
    Member a = member("u1", "userA", "닉A");
    Member b = member("u2", "userB", "닉B");

    a.anonymize();
    b.anonymize();

    assertThat(a.getNickNm()).isNotEqualTo(b.getNickNm());
  }

  @Test
  void 서로_다른_회원은_익명화_후에도_로그인ID가_겹치지_않는다() {
    Member a = member("u1", "userA", "닉A");
    Member b = member("u2", "userB", "닉B");

    a.anonymize();
    b.anonymize();

    assertThat(a.getLoginId()).isNotEqualTo(b.getLoginId());
  }

  /** 목록에서 누구인지 알 수 없되, 탈퇴한 계정임은 알아볼 수 있어야 한다. */
  @Test
  void 익명화된_닉네임은_탈퇴를_알아볼_수_있다() {
    Member m = member("u1", "userA", "닉A");

    m.anonymize();

    assertThat(m.getNickNm()).startsWith("탈퇴한 사용자");
    assertThat(m.getNickNm()).doesNotContain("닉A");
  }

  @Test
  void 개인정보_필드를_비운다() {
    Member m = member("u1", "userA", "닉A");

    m.anonymize();

    assertThat(m.getEmail()).isNull();
    assertThat(m.getSocialProfileUrl()).isNull();
    assertThat(m.getFileId()).isNull();
    assertThat(m.getProfileIcon()).isNull();
    assertThat(m.getDelYn()).isEqualTo("Y");
  }

  /** nick_nm 은 varchar(50) 이다. 넘치면 저장 자체가 실패한다. */
  @Test
  void 익명화된_값은_컬럼_길이를_넘지_않는다() {
    Member m = member("u1", "아주아주긴로그인아이디값입니다1234567890", "닉A");

    m.anonymize();

    assertThat(m.getNickNm().length()).isLessThanOrEqualTo(50);
    assertThat(m.getLoginId().length()).isLessThanOrEqualTo(50);
  }
}
