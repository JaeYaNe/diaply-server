package com.diaply.member.repository;

import com.diaply.member.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, String> {

  Optional<Member> findByLoginIdAndDelYn(String loginId, String delYn);
  boolean existsByLoginIdAndDelYn(String loginId, String delYn);
  boolean existsByNickNm(String nickNm);
}
