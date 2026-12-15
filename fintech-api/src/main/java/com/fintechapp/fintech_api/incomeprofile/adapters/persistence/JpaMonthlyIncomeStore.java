package com.fintechapp.fintech_api.incomeprofile.adapters.persistence;

import com.fintechapp.fintech_api.incomeprofile.application.ports.MonthlyIncomeStore;
import com.fintechapp.fintech_api.model.User;
import com.fintechapp.fintech_api.model.UserMonthlyIncome;
import com.fintechapp.fintech_api.repository.UserMonthlyIncomeRepository;
import com.fintechapp.fintech_api.repository.UserRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class JpaMonthlyIncomeStore implements MonthlyIncomeStore {

  private final UserMonthlyIncomeRepository userMonthlyIncomeRepository;

  private final UserRepository userRepository;
  private final JdbcTemplate jdbc;

  public JpaMonthlyIncomeStore(
      UserMonthlyIncomeRepository userMonthlyIncomeRepository, UserRepository userRepository, JdbcTemplate jdbc) {
    this.jdbc = jdbc;
    this.userMonthlyIncomeRepository = userMonthlyIncomeRepository;
    this.userRepository = userRepository;
  }

  @Override
  @Transactional(readOnly = true)
  public double resolveForMonth(String ownerId, Instant targetMonthStart) {
    return userMonthlyIncomeRepository
        .findTopByUser_IdAndMonthStartLessThanEqualOrderByMonthStartDesc(ownerId, targetMonthStart)
        .map(UserMonthlyIncome::getIncome)
        .orElse(0d);
  }

  @Override
  @Transactional
  public void upsertForMonth(String ownerId, Instant targetMonthStart, double income) {
    write(ownerId, targetMonthStart, income, null);
  }

  @Override
  @Transactional
  public void upsertExact(String ownerId, Instant monthStart, BigDecimal amount) {
    write(ownerId, monthStart, amount.doubleValue(), amount);
  }

  private void write(String ownerId, Instant targetMonthStart, double income, BigDecimal exact) {
    // Serialize every income write with currency changes, including direct callers.
    User lockedUser =
        userRepository
            .findByIdForUpdate(ownerId)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));

    UserMonthlyIncome monthlyIncome =
        userMonthlyIncomeRepository
            .findByUser_IdAndMonthStart(ownerId, targetMonthStart)
            .orElseGet(() -> {
              UserMonthlyIncome created = new UserMonthlyIncome();
              created.setUser(lockedUser);
              created.setMonthStart(targetMonthStart);
              return created;
            });

    monthlyIncome.setIncome(income);
    var saved = userMonthlyIncomeRepository.saveAndFlush(monthlyIncome);
    // Hibernate may skip an unchanged numeric overwrite. Clear provenance even then.
    if (exact == null) {
      jdbc.update(
          "UPDATE user_monthly_incomes SET income_exact = NULL, income_currency = NULL "
              + "WHERE id = ? AND user_id = ? AND income_exact IS NOT NULL",
          saved.getId(), ownerId);
    } else {
      int written = jdbc.update(
          "UPDATE user_monthly_incomes SET income_exact = ?, income_currency = ? "
              + "WHERE id = ? AND user_id = ?",
          exact, lockedUser.getCurrency(), saved.getId(), ownerId);
      if (written != 1) throw new IllegalStateException("Missing income baseline");
    }
  }

  @Override
  @Transactional(readOnly = true)
  public boolean existsForUser(String userId) {
    return userMonthlyIncomeRepository.existsByUser_Id(userId);
  }

  @Override
  @Transactional
  public void deleteByUserId(String userId) {
    userMonthlyIncomeRepository.deleteByUser_Id(userId);
  }
}
