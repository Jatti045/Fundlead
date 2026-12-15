package com.fintechapp.fintech_api.incomeprofile.application;

import com.fintechapp.fintech_api.incomeprofile.application.api.IncomeSummaryQuery;
import com.fintechapp.fintech_api.incomeprofile.application.ports.IncomeProfileReader;
import com.fintechapp.fintech_api.incomeprofile.domain.IncomeMonth;
import java.time.YearMonth;

public final class GetMonthlyIncomeProfile implements IncomeSummaryQuery {
  private final IncomeProfileReader reader;

  public GetMonthlyIncomeProfile(IncomeProfileReader reader) {
    this.reader = reader;
  }

  public MonthlyIncomeProfile execute(String ownerId, String month, String year) {
    // Preserve missing-owner precedence over invalid values supplied by an authenticated caller.
    var profile = reader.findProfile(ownerId).orElseThrow(ProfileNotFound::new);
    var period = IncomeMonth.parse(month, year);
    var amounts = summary(ownerId, period);
    return new MonthlyIncomeProfile(profile, amounts.expected(), amounts.actual());
  }

  @Override
  public Summary forMonth(String ownerId, YearMonth period) {
    return summary(ownerId, new IncomeMonth(period.getYear(), period.getMonthValue() - 1));
  }

  private Summary summary(String ownerId, IncomeMonth period) {
    var start = period.start();
    double expected = reader.findExpectedIncome(ownerId, start).orElse(0d);
    double actual = reader.sumActualIncome(ownerId, start, period.endExclusive());
    return new Summary(expected, actual);
  }

  public static final class ProfileNotFound extends RuntimeException {}
}
