package com.diaply.auth.service;

import com.diaply.member.entity.Member;
import com.diaply.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

  private final MemberRepository memberRepository;

  /** username = USER_ID (PK) */
  @Override
  public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
    // 탈퇴 전에 발급된 토큰은 만료 전까지 살아 있다. 여기서 막지 않으면
    // 탈퇴한 계정이 그대로 글을 쓰고 그룹을 만들 수 있다.
    Member member = memberRepository.findById(userId)
        .filter(m -> !"Y".equals(m.getDelYn()))
        .orElseThrow(() -> new UsernameNotFoundException("회원 없음: " + userId));

    String role = "Y".equals(member.getAuthon()) ? "ROLE_ADMIN" : "ROLE_USER";
    return new User(
        member.getId(),
        member.getPw() != null ? member.getPw() : "",
        List.of(new SimpleGrantedAuthority(role))
    );
  }
}
