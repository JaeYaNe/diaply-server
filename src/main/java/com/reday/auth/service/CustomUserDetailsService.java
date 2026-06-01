package com.reday.auth.service;

import com.reday.member.entity.Member;
import com.reday.member.repository.MemberRepository;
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
    Member member = memberRepository.findById(userId)
        .orElseThrow(() -> new UsernameNotFoundException("회원 없음: " + userId));

    String role = "Y".equals(member.getAuthon()) ? "ROLE_ADMIN" : "ROLE_USER";
    return new User(
        member.getId(),
        member.getPw() != null ? member.getPw() : "",
        List.of(new SimpleGrantedAuthority(role))
    );
  }
}
