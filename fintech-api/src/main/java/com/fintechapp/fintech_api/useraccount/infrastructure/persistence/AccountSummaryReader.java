package com.fintechapp.fintech_api.useraccount.infrastructure.persistence;

import com.fintechapp.fintech_api.incomeprofile.application.api.IncomeSummaryQuery;
import com.fintechapp.fintech_api.model.User;
import com.fintechapp.fintech_api.useraccount.application.ports.UserAccounts.Profile;
import java.time.YearMonth;
import java.time.ZoneOffset;
import org.springframework.stereotype.Component;

@Component
public class AccountSummaryReader {
  private final IncomeSummaryQuery income;

  public AccountSummaryReader(IncomeSummaryQuery income) {
    this.income = income;
  }

  public Profile read(User user) {
    YearMonth now = YearMonth.now(ZoneOffset.UTC);
    var amounts = income.forMonth(user.getId(), now);
    return new Profile(
        user.getId(),
        user.getUsername(),
        user.getEmail(),
        user.getProfilePic(),
        user.getCurrency(),
        user.isSetupComplete(),
        amounts.expected(),
        amounts.actual(),
        user.getCreatedAt(),
        user.getUpdatedAt());
  }
}
