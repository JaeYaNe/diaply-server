package com.diaply.credit.service;

import com.diaply.credit.dto.CreditBalanceResponse;
import com.diaply.credit.entity.CreditAccount;
import com.diaply.credit.entity.CreditHistory;
import com.diaply.credit.repository.CreditAccountRepository;
import com.diaply.credit.repository.CreditHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreditServiceImpl implements CreditService {

  private final CreditAccountRepository accountRepository;
  private final CreditHistoryRepository historyRepository;

  @Override
  @Transactional
  public CreditAccount getOrCreate(String userId) {
    return accountRepository.findById(userId)
        .orElseGet(() -> accountRepository.save(
            CreditAccount.builder()
                .userId(userId)
                .balance(0L)
                .totalEarned(0L)
                .streakDays(0)
                .build()));
  }

  @Override
  @Transactional
  public void earnOnWrite(String userId, String diaryId) {
    CreditAccount account = getOrCreate(userId);
    LocalDate today = LocalDate.now();

    if (today.equals(account.getLastEarnDt())) {
      return;
    }

    LocalDate yesterday = today.minusDays(1);
    if (yesterday.equals(account.getLastEarnDt())) {
      account.setStreakDays(account.getStreakDays() + 1);
    } else {
      account.setStreakDays(1);
    }

    earn(account, diaryId, 1L, "DAILY_WRITE");

    int streak = account.getStreakDays();
    if (streak == 3) {
      earn(account, diaryId, 2L, "STREAK_3");
    } else if (streak == 7) {
      earn(account, diaryId, 5L, "STREAK_7");
    } else if (streak == 30) {
      earn(account, diaryId, 15L, "STREAK_30");
    }

    account.setLastEarnDt(today);
    accountRepository.save(account);
  }

  @Override
  public CreditBalanceResponse getBalance(String userId) {
    CreditAccount account = getOrCreate(userId);
    int streak = CreditStreak.effective(
        account.getStreakDays(), account.getLastEarnDt(), LocalDate.now());

    int nextBonusAt;
    long nextBonusAmount;
    if (streak < 3) {
      nextBonusAt = 3;
      nextBonusAmount = 2L;
    } else if (streak < 7) {
      nextBonusAt = 7;
      nextBonusAmount = 5L;
    } else if (streak < 30) {
      nextBonusAt = 30;
      nextBonusAmount = 15L;
    } else {
      nextBonusAt = 30;
      nextBonusAmount = 15L;
    }

    return new CreditBalanceResponse(
        account.getBalance(),
        account.getTotalEarned(),
        streak,
        nextBonusAt,
        nextBonusAmount
    );
  }

  private void earn(CreditAccount account, String refId, long amount, String reason) {
    account.setBalance(account.getBalance() + amount);
    account.setTotalEarned(account.getTotalEarned() + amount);
    historyRepository.save(CreditHistory.builder()
        .userId(account.getUserId())
        .amount(amount)
        .reason(reason)
        .refId(refId)
        .build());
  }
}
