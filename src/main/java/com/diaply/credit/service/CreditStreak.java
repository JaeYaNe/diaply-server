package com.diaply.credit.service;

import java.time.LocalDate;

/**
 * 저장된 연속 작성일수의 조회 시점 유효값.
 *
 * <p>적립이 끊기면 DB 값은 그대로 남는다(다음 쓰기에서야 1로 재설정된다).
 * 읽을 때도 끊김을 판정해야 "두 달 전에 멈춘 연속 12일"이 화면에 나가지 않는다.
 */
public final class CreditStreak {

  private CreditStreak() {
  }

  public static int effective(int storedStreakDays, LocalDate lastEarnDt, LocalDate today) {
    if (lastEarnDt == null) {
      return 0;
    }
    // 오늘은 아직 진행 중이라 어제까지 이어진 연속은 유지한다.
    if (lastEarnDt.isBefore(today.minusDays(1))) {
      return 0;
    }
    return storedStreakDays;
  }
}
