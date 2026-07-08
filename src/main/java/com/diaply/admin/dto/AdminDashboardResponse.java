package com.diaply.admin.dto;

import java.util.List;

public record AdminDashboardResponse(
    long totalUsers,
    long totalDiaries,
    long diariesToday,
    long aiUsageToday,
    long activeGroups,
    List<DailyCount> userJoinTrend,
    List<DailyCount> diaryWriteTrend,
    List<DailyCount> aiUsageTrend,
    List<TypeCount> socialTypeDistrib
) {
  public record DailyCount(String date, long count) {}
  public record TypeCount(String type, long count) {}
}
