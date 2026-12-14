package com.fintechapp.fintech_api.useraccount.application;

public final class AccountRejection extends RuntimeException {
  private final Failure failure;

  public AccountRejection(Failure failure, String message) {
    super(message);
    this.failure = failure;
  }

  public Failure failure() {
    return failure;
  }

  public enum Failure {
    NOT_FOUND,
    INVALID_INPUT,
    UNAUTHENTICATED,
    FORBIDDEN,
    SESSION_REVOKED
  }
}
