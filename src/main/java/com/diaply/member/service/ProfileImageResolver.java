package com.diaply.member.service;

import com.diaply.member.entity.Member;

import java.util.Map;

/**
 * 프로필로 내려줄 이미지 URL을 정한다. 우선순위는 업로드 사진 > 이모지 > 소셜 프로필 사진.
 *
 * <p>클라이언트는 URL이 있으면 사진을 그리고 없을 때만 이모지를 그린다. 그래서 이모지를
 * 고른 회원에게 소셜 사진 URL을 내려주면 이모지가 영영 보이지 않는다. 소셜 로그인 회원은
 * socialProfileUrl이 항상 채워져 있어 이 실수가 그들에게만 드러난다.
 *
 * <p>이 규칙은 반드시 여기 한 곳에만 둔다. 서비스마다 복붙하면 한 곳을 고쳐도 다른 화면에서
 * 되살아난다(마이페이지만 고쳐지고 피드·상세·댓글이 남았던 이력).
 */
public final class ProfileImageResolver {

  private ProfileImageResolver() {}

  /**
   * @param member 대상 회원. null이면 null을 반환한다.
   * @param imageUrlByFileId 미리 조회해 둔 fileId → URL 맵. 배치 조회 경로에서 쓴다.
   */
  public static String resolve(Member member, Map<String, String> imageUrlByFileId) {
    if (member == null) return null;
    String fileId = member.getFileId();
    if (fileId != null) {
      String uploaded = imageUrlByFileId == null ? null : imageUrlByFileId.get(fileId);
      if (uploaded != null) return uploaded;
      // 파일 레코드를 못 찾았다고 소셜 사진으로 되돌리면 이모지 사용자가 다시 사진을 보게 된다.
    }
    String icon = member.getProfileIcon();
    if (icon != null && !icon.isBlank()) return null;
    return member.getSocialProfileUrl();
  }
}
