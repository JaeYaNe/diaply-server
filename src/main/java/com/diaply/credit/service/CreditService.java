package com.diaply.credit.service;

import com.diaply.credit.dto.CreditBalanceResponse;
import com.diaply.credit.entity.CreditAccount;

public interface CreditService {
  CreditAccount getOrCreate(String userId);
  void earnOnWrite(String userId, String diaryId);
  CreditBalanceResponse getBalance(String userId);
}
