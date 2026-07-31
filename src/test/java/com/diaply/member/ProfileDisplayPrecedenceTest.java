package com.diaply.member;

import com.diaply.file.repository.FileGroupRepository;
import com.diaply.file.repository.FileInfoRepository;
import com.diaply.file.client.SupabaseStorageClient;
import com.diaply.group.repository.GroupMemberRepository;
import com.diaply.member.dto.MemberResponse;
import com.diaply.member.entity.Member;
import com.diaply.member.repository.MemberRepository;
import com.diaply.member.service.MemberServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

/**
 * 프로필은 사진과 이모지 중 하나만 노출된다. 우선순위가 어긋나면 이모지를 골라도
 * 사진이 계속 보여 되돌릴 수 없다(2026-07-31 iOS 검증에서 발견).
 */
@ExtendWith(MockitoExtension.class)
class ProfileDisplayPrecedenceTest {

  @Mock MemberRepository memberRepository;
  @Mock PasswordEncoder passwordEncoder;
  @Mock FileInfoRepository fileInfoRepository;
  @Mock FileGroupRepository fileGroupRepository;
  @Mock SupabaseStorageClient storageClient;
  @Mock GroupMemberRepository groupMemberRepository;

  @InjectMocks MemberServiceImpl service;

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
  void 이모지를_고르면_업로드_사진_참조가_해제된다() {
    Member m = member("file-1", null, null);
    given(memberRepository.findById("u1")).willReturn(Optional.of(m));

    MemberResponse res = service.updateProfileIcon("u1", "🐼");

    assertThat(m.getFileId()).isNull();
    assertThat(res.getProfileIcon()).isEqualTo("🐼");
    assertThat(res.getProfileImageUrl()).isNull();
  }

  @Test
  void 이모지를_고른_소셜회원에게는_소셜사진_URL을_내리지_않는다() {
    Member m = member(null, null, "https://k.kakaocdn.net/profile.jpg");
    given(memberRepository.findById("u1")).willReturn(Optional.of(m));

    MemberResponse res = service.updateProfileIcon("u1", "🦄");

    assertThat(res.getProfileImageUrl()).isNull();
    assertThat(res.getProfileIcon()).isEqualTo("🦄");
  }

  @Test
  void 이모지가_없으면_소셜사진을_그대로_쓴다() {
    Member m = member(null, null, "https://k.kakaocdn.net/profile.jpg");
    given(memberRepository.findById("u1")).willReturn(Optional.of(m));

    MemberResponse res = service.getMyProfile("u1");

    assertThat(res.getProfileImageUrl()).isEqualTo("https://k.kakaocdn.net/profile.jpg");
  }
}
