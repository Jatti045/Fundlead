package com.fintechapp.fintech_api.incomeupdate.infrastructure;

import com.fintechapp.fintech_api.incomeupdate.application.IncomeUpdateProfile;
import com.fintechapp.fintech_api.incomeupdate.application.UpdateIncomeBaseline;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TransactionalIncomeUpdate {
  private final UpdateIncomeBaseline operation;

  public TransactionalIncomeUpdate(UpdateIncomeBaseline operation) {
    this.operation = operation;
  }

  @Transactional
  public IncomeUpdateProfile execute(String ownerId, Double amount, String decimal, Integer month, Integer year) {
    return operation.execute(ownerId, amount, decimal, month, year);
  }
}
