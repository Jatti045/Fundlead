package com.fintechapp.fintech_api.categorization.application.ports;

import java.util.List;

/** Opens the historical edit under the owner's write lock in the caller's transaction. */
public interface HistoricalRuleFacade {
  PreparedApplication prepare(String ownerId, String ruleId);

  interface PreparedApplication {
    Preview preview();

    /** Skips disabled transactions and appends a journal entry only for a changed state. */
    boolean applyTo(String transactionId);

    String saveJournal();

    void evictAfterCommit();
  }

  record Match(String transactionId, String winnerId) {}

  record Preview(String token, List<Match> matches) {}
}
