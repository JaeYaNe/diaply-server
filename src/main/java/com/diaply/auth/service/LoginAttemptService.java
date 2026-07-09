package com.diaply.auth.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.stereotype.Service;

import java.time.Duration;

/** 로그인 무차별 대입 방어: IP별 실패 횟수를 카운트해 임계 초과 시 차단. 성공 시 초기화. */
@Service
public class LoginAttemptService {

  private static final int MAX_ATTEMPTS = 10;

  private final Cache<String, Integer> attempts = Caffeine.newBuilder()
      .expireAfterWrite(Duration.ofMinutes(10))
      .maximumSize(10_000)
      .build();

  public boolean isBlocked(String key) {
    Integer count = attempts.getIfPresent(key);
    return count != null && count >= MAX_ATTEMPTS;
  }

  public void recordFailure(String key) {
    attempts.asMap().merge(key, 1, Integer::sum);
  }

  public void reset(String key) {
    attempts.invalidate(key);
  }
}
