package com.diaply.credit;

import com.diaply.credit.service.CreditStreak;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 크레딧 연속 작성일수의 조회 시점 유효값.
 *
 * <p>끊김 판정이 쓰기 시점(earnOnWrite)에만 있어서, 마지막 작성이 두 달 전이어도
 * DB의 streak_days 가 그대로 남아 조회에서 "연속 N일"로 나갔다. 끊김은 읽을 때도 판정한다.
 */
class CreditStreakTest {

  private static final LocalDate TODAY = LocalDate.of(2026, 10, 1);

  @Test
  void 오늘_적립했으면_그대로() {
    assertThat(CreditStreak.effective(5, LocalDate.of(2026, 10, 1), TODAY)).isEqualTo(5);
  }

  // 오늘은 아직 진행 중이라 어제까지 이어진 연속은 유지한다.
  @Test
  void 어제_적립했으면_그대로() {
    assertThat(CreditStreak.effective(5, LocalDate.of(2026, 9, 30), TODAY)).isEqualTo(5);
  }

  // 핵심 회귀: 8월에 끊긴 streak 이 조회에서 되살아나던 문제.
  @Test
  void 이틀_이상_비었으면_0() {
    assertThat(CreditStreak.effective(12, LocalDate.of(2026, 9, 29), TODAY)).isZero();
    assertThat(CreditStreak.effective(12, LocalDate.of(2026, 8, 30), TODAY)).isZero();
  }

  @Test
  void 적립_이력이_없으면_0() {
    assertThat(CreditStreak.effective(7, null, TODAY)).isZero();
  }
}
