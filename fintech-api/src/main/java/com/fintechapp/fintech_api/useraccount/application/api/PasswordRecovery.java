package com.fintechapp.fintech_api.useraccount.application.api;

import com.fintechapp.fintech_api.useraccount.domain.EmailAddress;

public interface PasswordRecovery {
  void request(EmailAddress email, String source);

  Result verify(
      EmailAddress email,
      String source,
      String otp,
      boolean verifyOnly,
      String password,
      String confirmation);

  enum Result {
    INVALID_CODE,
    VERIFIED,
    REQUIRED,
    LENGTH,
    MISMATCH,
    RESET
  }

  final class Limited extends RuntimeException {}
}
