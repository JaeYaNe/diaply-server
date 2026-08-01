package com.diaply.member;

import com.diaply.member.entity.Member;
import com.diaply.member.service.ProfileImageResolver;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 프로필 노출 우선순위: 업로드 사진 > 이모지 > 소셜 프로필 사진.
 *
 * <p>이 규칙이 서비스마다 복붙돼 있어 한 곳만 고치면 다른 화면에서 되살아났다.
 * (마이페이지는 고쳐졌는데 피드·상세·댓글은 소셜 사진이 이모지를 덮던 문제)
 * 규칙은 여기 한 곳에만 둔다.
 */
class ProfileImageResolverTest {

  private Member member(String fileId, String icon, String socialUrl) {
    return Member.builder()
        .id("u1")
        .loginId("tester")
        .nickNm("테스터")
        .fileId(fileId)
        .profileIcon(icon)
        .socialProfileUrl(socialUrl)
        .build();
  }

  @Test
  void 업로드_사진이_있으면_사진이_이긴다() {
    Member m = member("f1", "🐼", "https://social/me.jpg");

    String url = ProfileImageResolver.resolve(m, Map.of("f1", "https://s3/photo.jpg"));

    assertThat(url).isEqualTo("https://s3/photo.jpg");
  }

  // 핵심 회귀: 소셜 로그인 사용자는 socialProfileUrl 이 항상 채워져 있어,
  // 이모지를 골라도 URL 이 내려가면 클라이언트가 사진을 우선 그린다.
  @Test
  void 이모지를_고르면_소셜_사진을_내리지_않는다() {
    Member m = member(null, "🐼", "https://social/me.jpg");

    assertThat(ProfileImageResolver.resolve(m, Map.of())).isNull();
  }

  @Test
  void 이모지가_없으면_소셜_사진을_쓴다() {
    Member m = member(null, null, "https://social/me.jpg");

    assertThat(ProfileImageResolver.resolve(m, Map.of())).isEqualTo("https://social/me.jpg");
  }

  @Test
  void 빈_문자열_이모지는_고르지_않은_것으로_본다() {
    Member m = member(null, "  ", "https://social/me.jpg");

    assertThat(ProfileImageResolver.resolve(m, Map.of())).isEqualTo("https://social/me.jpg");
  }

  // 파일 레코드가 사라졌다고 소셜 사진으로 되돌아가면 이모지 사용자가 다시 사진을 보게 된다.
  @Test
  void 사진_레코드를_못_찾으면_이모지_규칙으로_내려간다() {
    Member withIcon = member("missing", "🐼", "https://social/me.jpg");
    assertThat(ProfileImageResolver.resolve(withIcon, Map.of())).isNull();

    Member noIcon = member("missing", null, "https://social/me.jpg");
    assertThat(ProfileImageResolver.resolve(noIcon, Map.of())).isEqualTo("https://social/me.jpg");
  }

  @Test
  void 회원이_없으면_null() {
    assertThat(ProfileImageResolver.resolve(null, Map.of())).isNull();
  }

  @Test
  void 사진도_이모지도_소셜도_없으면_null() {
    assertThat(ProfileImageResolver.resolve(member(null, null, null), Map.of())).isNull();
  }
}
