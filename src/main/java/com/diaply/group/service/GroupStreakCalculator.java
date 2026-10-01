package com.diaply.group.service;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Set;
import java.util.TreeSet;

/**
 * 그룹 연속 기록일수. 그룹에 1명 이상 일기를 쓴 날이 끊기지 않고 이어진 일수다.
 *
 * <p>오늘은 아직 진행 중인 날이라 "오늘 안 썼다"가 연속을 끊지 않는다.
 * 어제까지 이어졌으면 유지하고, 어제도 비었으면 0이다.
 */
public final class GroupStreakCalculator {

  private GroupStreakCalculator() {
  }

  public static int calculate(Collection<LocalDate> writeDates, LocalDate today) {
    if (writeDates == null || writeDates.isEmpty()) {
      return 0;
    }

    // 중복 제거 + 내림차순. 호출자의 정렬·중복에 의존하지 않는다.
    Set<LocalDate> dates = new TreeSet<>(java.util.Comparator.reverseOrder());
    for (LocalDate d : writeDates) {
      if (d != null && !d.isAfter(today)) {
        dates.add(d);
      }
    }
    if (dates.isEmpty()) {
      return 0;
    }

    LocalDate latest = dates.iterator().next();
    LocalDate expected = latest.equals(today) ? today : today.minusDays(1);
    if (!latest.equals(expected)) {
      return 0;
    }

    int streak = 0;
    for (LocalDate d : dates) {
      if (!d.equals(expected)) {
        break;
      }
      streak++;
      expected = expected.minusDays(1);
    }
    return streak;
  }
}
