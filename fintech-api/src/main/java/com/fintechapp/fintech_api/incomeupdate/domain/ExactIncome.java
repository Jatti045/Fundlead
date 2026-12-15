package com.fintechapp.fintech_api.incomeupdate.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

public final class ExactIncome {
  private ExactIncome() {}

  public static BigDecimal parse(String input, String currency) {
    if (currency == null || input == null || input.length() > 512
        || !input.matches("[0-9]+(?:[.][0-9]+)?")) throw new Invalid();
    try {
      int scale = Currency.getInstance(currency).getDefaultFractionDigits();
      if (scale < 0) throw new Invalid();
      var value = new BigDecimal(input).setScale(scale, RoundingMode.UNNECESSARY);
      double legacy = value.doubleValue();
      if (!Double.isFinite(legacy) || BigDecimal.valueOf(legacy).compareTo(value) != 0) {
        throw new Invalid();
      }
      return value;
    } catch (IllegalArgumentException | ArithmeticException invalid) {
      throw new Invalid();
    }
  }

  public static final class Invalid extends RuntimeException {}
}
