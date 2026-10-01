package com.diaply.group;

import com.diaply.group.service.GroupStreakCalculator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 그룹 연속 기록일수. 그룹에 1명 이상 일기를 쓴 날이 끊기지 않고 이어진 일수다.
 *
 * <p>웹 홈 화면이 "🔥 연속 기록 중" 배지를 데이터 없이 하드코딩해 두는 바람에
 * 8월 이후 기록이 없는 그룹에도 배지가 떴다. 규칙은 여기 한 곳에만 둔다.
 *
 * <p>오늘은 아직 진행 중인 날이라 "오늘 안 썼다"가 연속을 끊지 않는다.
 * 어제까지 이어졌으면 연속은 유지되고, 어제도 비었으면 0이다.
 */
class GroupStreakCalculatorTest {

  private static final LocalDate TODAY = LocalDate.of(2026, 10, 1);

  @Test
  void 기록이_없으면_0() {
    assertThat(GroupStreakCalculator.calculate(List.of(), TODAY)).isZero();
  }

  @Test
  void 오늘부터_연속이면_오늘을_센다() {
    List<LocalDate> dates = List.of(
        LocalDate.of(2026, 10, 1),
        LocalDate.of(2026, 9, 30),
        LocalDate.of(2026, 9, 29));

    assertThat(GroupStreakCalculator.calculate(dates, TODAY)).isEqualTo(3);
  }

  // 오늘은 아직 끝나지 않은 날이다. 오늘 안 썼다고 어제까지의 연속을 끊지 않는다.
  @Test
  void 오늘_안_썼어도_어제까지_이어지면_유지된다() {
    List<LocalDate> dates = List.of(
        LocalDate.of(2026, 9, 30),
        LocalDate.of(2026, 9, 29));

    assertThat(GroupStreakCalculator.calculate(dates, TODAY)).isEqualTo(2);
  }

  // 핵심 회귀: 사용자가 신고한 증상. 8월에 끊긴 그룹은 0이어야 한다.
  @Test
  void 마지막_기록이_오래됐으면_0() {
    List<LocalDate> dates = List.of(
        LocalDate.of(2026, 8, 30),
        LocalDate.of(2026, 8, 29),
        LocalDate.of(2026, 8, 28));

    assertThat(GroupStreakCalculator.calculate(dates, TODAY)).isZero();
  }

  @Test
  void 중간에_빈_날이_있으면_거기서_끊긴다() {
    List<LocalDate> dates = List.of(
        LocalDate.of(2026, 10, 1),
        LocalDate.of(2026, 9, 30),
        // 9/29 없음
        LocalDate.of(2026, 9, 28),
        LocalDate.of(2026, 9, 27));

    assertThat(GroupStreakCalculator.calculate(dates, TODAY)).isEqualTo(2);
  }

  @Test
  void 오늘_하루만_있으면_1() {
    assertThat(GroupStreakCalculator.calculate(List.of(TODAY), TODAY)).isEqualTo(1);
  }

  // 같은 날 여러 명이 써도 하루는 하루다. 호출자가 중복을 흘려도 버틴다.
  @Test
  void 같은_날짜가_중복돼도_하루로_센다() {
    List<LocalDate> dates = List.of(
        LocalDate.of(2026, 10, 1),
        LocalDate.of(2026, 10, 1),
        LocalDate.of(2026, 9, 30));

    assertThat(GroupStreakCalculator.calculate(dates, TODAY)).isEqualTo(2);
  }

  // 날짜 정렬을 호출자에게 맡기면 쿼리가 바뀔 때 조용히 깨진다.
  @Test
  void 정렬되지_않은_입력도_처리한다() {
    List<LocalDate> dates = List.of(
        LocalDate.of(2026, 9, 29),
        LocalDate.of(2026, 10, 1),
        LocalDate.of(2026, 9, 30));

    assertThat(GroupStreakCalculator.calculate(dates, TODAY)).isEqualTo(3);
  }

  // 미래 날짜는 집계에서 무시한다(기기 시계 오차·타임존 경계).
  @Test
  void 미래_날짜는_무시한다() {
    List<LocalDate> dates = List.of(
        LocalDate.of(2026, 10, 5),
        LocalDate.of(2026, 10, 1),
        LocalDate.of(2026, 9, 30));

    assertThat(GroupStreakCalculator.calculate(dates, TODAY)).isEqualTo(2);
  }
}
