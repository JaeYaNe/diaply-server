package com.diaply.member.repository;

import com.diaply.member.entity.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, String> {

  Optional<Member> findByLoginIdAndDelYn(String loginId, String delYn);
  boolean existsByLoginIdAndDelYn(String loginId, String delYn);
  boolean existsByNickNm(String nickNm);

  long countByDelYn(String delYn);

  Page<Member> findByDelYnOrderByRegisterDateDesc(String delYn, Pageable pageable);

  @Query(value = "SELECT register_date, COUNT(*) FROM tb_user WHERE del_yn = 'N' AND register_date >= :from GROUP BY register_date ORDER BY register_date", nativeQuery = true)
  List<Object[]> countJoinByDate(@Param("from") LocalDate from);

  @Query("SELECT m.serviceType, COUNT(m) FROM Member m WHERE m.delYn = 'N' GROUP BY m.serviceType")
  List<Object[]> countByServiceType();

  @Query("SELECT m FROM Member m WHERE m.delYn = 'N' AND (m.nickNm LIKE %:kw% OR m.loginId LIKE %:kw%) ORDER BY m.registerDate DESC")
  Page<Member> searchByKeyword(@Param("kw") String kw, Pageable pageable);

  List<Member> findAllByDelYn(String delYn);
}
