package com.diaply.ai.service;

public interface AiCallLogService {

  String CALL_TYPE_REVIEW = "REVIEW";
  String CALL_TYPE_CHUNK  = "CHUNK";

  /**
   * 호출 자리를 먼저 잡는다. 별도 트랜잭션으로 즉시 커밋되므로 동시 요청이 서로의 선점을 본다.
   *
   * @return 호출 ID
   */
  String reserve(String userId, String diaryId, String callType, String tmplKey);

  /** 오늘 사용량. CANCELED 제외, 실패 포함. */
  long countTodayUsage(String userId, String callType);

  void markDone(String callId, String provider, String model, long elapsedMs);

  void markFailed(String callId, String errorCode, long elapsedMs);

  /** 한도 초과로 선점을 되돌린다. 이 행은 사용량에서 빠진다. */
  void cancel(String callId);
}
