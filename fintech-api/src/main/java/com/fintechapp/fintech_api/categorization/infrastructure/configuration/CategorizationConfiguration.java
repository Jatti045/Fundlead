package com.fintechapp.fintech_api.categorization.infrastructure.configuration;

import com.fintechapp.fintech_api.categorization.application.ApplyHistoricalRule;
import com.fintechapp.fintech_api.categorization.application.ports.HistoricalRuleFacade;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CategorizationConfiguration {
  @Bean
  ApplyHistoricalRule applyHistoricalRule(HistoricalRuleFacade rules) {
    return new ApplyHistoricalRule(rules);
  }
}
