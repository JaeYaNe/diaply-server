package com.diaply.admin.dto;

import java.time.LocalDate;
import java.util.List;

public record AdminAiStatsResponse(
    long todayTotal,
    long aiLimit,
    long failedToday,
    long avgElapsedMs,
    List<DailyCount> last7days,
    List<UserCount> topUsers
) {
  public record DailyCount(LocalDate date, long count) {}
  public record UserCount(String userId, long count) {}
}
