package com.diaply.credit.repository;

import com.diaply.credit.entity.CreditAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CreditAccountRepository extends JpaRepository<CreditAccount, String> {

  @Query("SELECT COALESCE(SUM(c.balance), 0) FROM CreditAccount c")
  long sumTotalBalance();
}
