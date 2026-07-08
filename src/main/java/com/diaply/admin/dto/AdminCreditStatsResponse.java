package com.diaply.admin.dto;

public record AdminCreditStatsResponse(
    long totalBalance,
    long recentEarned
) {}
