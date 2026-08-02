package com.diaply.auth.service;

import com.diaply.member.entity.Member;
import com.diaply.member.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

  @Mock
  private MemberRepository memberRepository;

  @InjectMocks
  private CustomUserDetailsService service;

  @Test
  void 살아있는_회원은_인증된다() {
    Member member = Member.builder()
        .id("U0001")
        .loginId("kmj01103")
        .pw("hashed")
        .nickNm("재야네")
        .build();
    when(memberRepository.findById("U0001")).thenReturn(Optional.of(member));

    assertThat(service.loadUserByUsername("U0001").getUsername()).isEqualTo("U0001");
  }

  // 탈퇴 전에 발급된 토큰은 만료 전까지 살아 있다. 여기서 막지 않으면
  // 탈퇴한 계정이 그대로 글을 쓰고 그룹을 만들 수 있다.
  @Test
  void 탈퇴한_회원은_거부된다() {
    Member member = Member.builder()
        .id("U0002")
        .loginId("kmj01103")
        .pw("hashed")
        .nickNm("재야네")
        .build();
    member.anonymize();
    when(memberRepository.findById("U0002")).thenReturn(Optional.of(member));

    assertThatThrownBy(() -> service.loadUserByUsername("U0002"))
        .isInstanceOf(UsernameNotFoundException.class);
  }
}
