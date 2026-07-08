package com.diaply.credit.dto;

public record CreditBalanceResponse(
    long balance,
    long totalEarned,
    int streakDays,
    int nextBonusAt,
    long nextBonusAmount
) {}
