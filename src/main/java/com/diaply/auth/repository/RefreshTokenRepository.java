package com.diaply.auth.repository;

import com.diaply.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {

  @Modifying
  @Query("delete from RefreshToken r where r.userId = :userId")
  void deleteAllByUserId(@Param("userId") String userId);

  @Modifying
  @Query("delete from RefreshToken r where r.userId = :userId and r.expiresAt < :now")
  void deleteExpiredByUserId(@Param("userId") String userId, @Param("now") LocalDateTime now);
}
