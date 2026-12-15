package com.fintechapp.fintech_api.useraccount.application;

import com.fintechapp.fintech_api.useraccount.application.api.PasswordRecovery.Result;
import com.fintechapp.fintech_api.useraccount.application.ports.UserPasswordHashes;
import com.fintechapp.fintech_api.useraccount.domain.NewPasswordPolicy;

public final class ResetPassword {
  private final VerifyResetCode codes;
  private final UserPasswordHashes hashes;

  public ResetPassword(VerifyResetCode codes, UserPasswordHashes hashes) {
    this.codes = codes;
    this.hashes = hashes;
  }

  public Result execute(
      String email, String otp, boolean verifyOnly, String password, String confirmation) {
    if (otp == null || otp.isBlank()) return Result.INVALID_CODE;
    var verified = codes.verify(email, otp);
    if (verified.isEmpty()) return Result.INVALID_CODE;
    if (verifyOnly) return Result.VERIFIED;
    if (password == null || password.isBlank() || confirmation == null || confirmation.isBlank())
      return Result.REQUIRED;
    if (!NewPasswordPolicy.accepts(password)) return Result.LENGTH;
    if (!password.equals(confirmation)) return Result.MISMATCH;
    verified.get().resetPasswordAndConsume(hashes.encode(password));
    return Result.RESET;
  }
}
