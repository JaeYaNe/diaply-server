package com.diaply.fcm.repository;

import com.diaply.fcm.entity.FcmToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FcmTokenRepository extends JpaRepository<FcmToken, String> {

  List<FcmToken> findByUserId(String userId);

  Optional<FcmToken> findByToken(String token);

  boolean existsByToken(String token);

  void deleteByToken(String token);
}
