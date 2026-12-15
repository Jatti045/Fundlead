package com.fintechapp.fintech_api.useraccount.application;

import com.fintechapp.fintech_api.useraccount.application.ports.PasswordRecoveryAccounts;
import com.fintechapp.fintech_api.useraccount.application.ports.RecoveryNotifications;
import com.fintechapp.fintech_api.useraccount.application.ports.UserPasswordHashes;
import java.time.Instant;

public final class RequestPasswordReset {
  private final java.util.function.Supplier<String> codes;
  private final PasswordRecoveryAccounts accounts;
  private final UserPasswordHashes encoder;
  private final RecoveryNotifications delivery;

  public RequestPasswordReset(
      PasswordRecoveryAccounts accounts,
      UserPasswordHashes encoder,
      RecoveryNotifications delivery,
      java.util.function.Supplier<String> codes) {
    this.codes = codes;
    this.accounts = accounts;
    this.encoder = encoder;
    this.delivery = delivery;
  }

  public void issueCode(String normalizedEmail) {
    // Equal hashing work for eligible, absent, and provider-only accounts.
    String otp = codes.get();
    String hash = encoder.encode(otp);
    var account = accounts.lockEligible(normalizedEmail).orElse(null);
    if (account == null) return;
    var previous = account.latestChallenge().orElse(null);
    if (previous != null && previous.state().isInResendCooldown(Instant.now())) return;
    account.replaceChallenge(hash, Instant.now().plusSeconds(900));
    delivery.sendAfterCommit(normalizedEmail, otp);
  }
}
