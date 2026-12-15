package com.fintechapp.fintech_api.incomeprofile.application.api;

import java.time.YearMonth;

public interface IncomeSummaryQuery {
  Summary forMonth(String ownerId, YearMonth period);

  record Summary(double expected, double actual) {}
}
