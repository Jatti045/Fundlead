package com.fintechapp.fintech_api.useraccount.application;

import com.fintechapp.fintech_api.useraccount.application.ports.PasswordRecoveryAccounts;
import com.fintechapp.fintech_api.useraccount.application.ports.PasswordRecoveryAccounts.LockedAccount;
import com.fintechapp.fintech_api.useraccount.application.ports.UserPasswordHashes;
import java.time.Instant;
import java.util.Optional;

public final class VerifyResetCode {
  private final PasswordRecoveryAccounts accounts;
  private final UserPasswordHashes encoder;
  private final String dummyHash;

  public VerifyResetCode(PasswordRecoveryAccounts accounts, UserPasswordHashes encoder) {
    this.accounts = accounts;
    this.encoder = encoder;
    dummyHash = encoder.encode("unavailable-recovery-challenge");
  }

  // The locked capability must stay inside the verification transaction.
  Optional<LockedAccount> verify(String normalizedEmail, String otp) {
    var account = accounts.lockEligible(normalizedEmail).orElse(null);
    var token = account == null ? null : account.latestChallenge().orElse(null);
    boolean usable = token != null && token.state().mayVerify(Instant.now());
    boolean matches = encoder.matches(otp, usable ? token.codeHash() : dummyHash);
    if (!usable) return Optional.empty();
    if (!matches) {
      account.recordFailure(token, token.state().failedAt(Instant.now()));
      return Optional.empty();
    }
    return Optional.of(account);
  }
}
