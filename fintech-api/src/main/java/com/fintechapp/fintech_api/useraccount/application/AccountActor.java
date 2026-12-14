package com.fintechapp.fintech_api.useraccount.application;

import com.fintechapp.fintech_api.useraccount.application.AccountRejection.Failure;

public record AccountActor(String userId, long sessionVersion) {
  static String requireOwner(AccountActor actor) {
    if (actor == null || actor.userId() == null || actor.userId().isBlank()) {
      throw new AccountRejection(Failure.UNAUTHENTICATED, "Unauthorized");
    }
    return actor.userId();
  }
}
