package com.fintechapp.fintech_api.dto.user;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import tools.jackson.databind.JsonNode;

public record UpdateMonthlyIncomeRequest(
    @DecimalMin(value = "0.0", message = "Monthly income cannot be negative") Double monthlyIncome,
    Integer month,
    Integer year,
    JsonNode monthlyIncomeDecimal) {

  // Keep the installed client's field error when neither alternative is present.
  @NotNull(message = "Monthly income is required")
  public Object getMonthlyIncome() {
    return hasDecimal() ? monthlyIncomeDecimal : monthlyIncome;
  }

  public boolean hasDecimal() {
    return monthlyIncomeDecimal != null && !monthlyIncomeDecimal.isNull();
  }
}
