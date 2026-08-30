package com.diaply.ai.service;

import com.diaply.ai.entity.AiCallLog;
import com.diaply.ai.repository.AiCallLogRepository;
import com.diaply.common.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * AI 호출을 건 단위로 기록한다.
 *
 * <p>모든 쓰기를 REQUIRES_NEW 로 커밋한다. 선점 행이 호출자 트랜잭션에 묶여 있으면 동시 요청이
 * 서로를 보지 못해 한도를 그대로 빠져나간다. 비동기 생성 결과도 호출자와 무관하게 남아야 한다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiCallLogServiceImpl implements AiCallLogService {

  private final AiCallLogRepository repository;

  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public String reserve(String userId, String diaryId, String callType, String tmplKey) {
    AiCallLog log = AiCallLog.builder()
        .callId(IdGenerator.generate())
        .userId(userId)
        .diaryId(diaryId)
        .callType(callType)
        .tmplKey(tmplKey)
        .status("RESERVED")
        .regDt(LocalDateTime.now())
        .build();
    return repository.save(log).getCallId();
  }

  @Override
  @Transactional(readOnly = true)
  public long countTodayUsage(String userId, String callType) {
    LocalDate today = LocalDate.now();
    return repository.countUsage(userId, callType, today.atStartOfDay(), today.plusDays(1).atStartOfDay());
  }

  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void markDone(String callId, String provider, String model, long elapsedMs) {
    repository.findById(callId).ifPresent(entry -> {
      entry.markDone(elapsedMs);
      entry.setProviderAndModel(provider, model);
      repository.save(entry);
    });
  }

  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void markFailed(String callId, String errorCode, long elapsedMs) {
    repository.findById(callId).ifPresent(entry -> {
      entry.markFailed(errorCode, elapsedMs);
      repository.save(entry);
    });
  }

  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void cancel(String callId) {
    repository.findById(callId).ifPresent(entry -> {
      entry.cancel();
      repository.save(entry);
    });
  }
}
