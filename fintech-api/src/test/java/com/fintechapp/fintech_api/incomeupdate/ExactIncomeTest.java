package com.fintechapp.fintech_api.incomeupdate;

import static org.junit.jupiter.api.Assertions.*;

import com.fintechapp.fintech_api.incomeupdate.domain.ExactIncome;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExactIncomeTest {
  @Test
  void isoScaleAndNumericResponseMustBothBeLossless() {
    assertEquals(new BigDecimal("0.00"), ExactIncome.parse("0", "USD"));
    assertEquals(new BigDecimal("12.30"), ExactIncome.parse("12.3000", "CAD"));
    assertEquals(new BigDecimal("12"), ExactIncome.parse("12", "JPY"));
    assertEquals(new BigDecimal("1.005"), ExactIncome.parse("1.005", "KWD"));
    assertThrows(ExactIncome.Invalid.class, () -> ExactIncome.parse("1.1", "JPY"));
    assertThrows(ExactIncome.Invalid.class, () -> ExactIncome.parse("1", "XXX"));
    assertThrows(ExactIncome.Invalid.class, () -> ExactIncome.parse("1", "ZZZ"));
    for (String input : List.of("-1", "1.005", "1e2", "NaN", "Infinity", " 2", "1.",
        "9007199254740993", "0.30000000000000004", "9".repeat(400), "0".repeat(513))) {
      assertThrows(ExactIncome.Invalid.class, () -> ExactIncome.parse(input, "USD"), input);
    }
  }
}
