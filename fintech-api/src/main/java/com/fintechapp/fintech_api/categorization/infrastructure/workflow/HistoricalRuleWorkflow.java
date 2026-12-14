package com.fintechapp.fintech_api.categorization.infrastructure.workflow;

import com.fintechapp.fintech_api.categorization.application.ApplyHistoricalRule;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class HistoricalRuleWorkflow {
  private final ApplyHistoricalRule apply;

  public HistoricalRuleWorkflow(ApplyHistoricalRule apply) {
    this.apply = apply;
  }

  @Transactional
  public ApplyHistoricalRule.Result apply(String ownerId, String ruleId, String token) {
    return apply.execute(ownerId, ruleId, token);
  }
}
