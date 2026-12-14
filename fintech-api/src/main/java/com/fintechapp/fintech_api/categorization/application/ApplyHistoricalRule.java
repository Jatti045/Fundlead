package com.fintechapp.fintech_api.categorization.application;

import com.fintechapp.fintech_api.categorization.application.ports.HistoricalRuleFacade;
import com.fintechapp.fintech_api.categorization.application.ports.HistoricalRuleFacade.Match;
import com.fintechapp.fintech_api.categorization.application.ports.HistoricalRuleFacade.PreparedApplication;
import com.fintechapp.fintech_api.categorization.application.ports.HistoricalRuleFacade.Preview;
import java.util.Objects;

public final class ApplyHistoricalRule {
  private final HistoricalRuleFacade rules;

  public ApplyHistoricalRule(HistoricalRuleFacade rules) {
    this.rules = rules;
  }

  public Result execute(String ownerId, String ruleId, String token) {
    PreparedApplication application = rules.prepare(ownerId, ruleId);
    Preview preview = application.preview();
    if (!Objects.equals(token, preview.token())) {
      throw new StalePreview();
    }
    int changed = 0;
    for (Match match : preview.matches()) {
      if (ruleId.equals(match.winnerId()) && application.applyTo(match.transactionId())) {
        changed++;
      }
    }
    String applicationId = application.saveJournal();
    if (changed > 0) {
      application.evictAfterCommit();
    }
    return new Result(applicationId, changed);
  }

  public record Result(String applicationId, int changed) {}

  public static final class StalePreview extends RuntimeException {}
}
