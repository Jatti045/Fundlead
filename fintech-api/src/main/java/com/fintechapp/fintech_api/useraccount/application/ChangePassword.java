package com.fintechapp.fintech_api.useraccount.application;

import com.fintechapp.fintech_api.useraccount.application.AccountRejection.Failure;
import com.fintechapp.fintech_api.useraccount.application.ports.AccountCredentialsFacade;
import com.fintechapp.fintech_api.useraccount.application.ports.UserPasswordHashes;
import com.fintechapp.fintech_api.useraccount.domain.NewPasswordPolicy;

public final class ChangePassword {
  private final AccountCredentialsFacade credentialsFacade;
  private final UserPasswordHashes passwordHashes;

  public ChangePassword(
      AccountCredentialsFacade credentialsFacade, UserPasswordHashes passwordHashes) {
    this.credentialsFacade = credentialsFacade;
    this.passwordHashes = passwordHashes;
  }

  public void execute(AccountActor authenticatedUser, PasswordChange request) {
    // Serialize with recovery and login; recheck a token admitted before another
    // password change.
    String ownerId = AccountActor.requireOwner(authenticatedUser);
    var credentials =
        credentialsFacade
            .lockCredentials(ownerId)
            .orElseThrow(() -> new AccountRejection(Failure.NOT_FOUND, "User not found."));
    if (authenticatedUser.sessionVersion() != credentials.sessionVersion()) {
      throw new AccountRejection(
          Failure.SESSION_REVOKED, "Session has been revoked. Please sign in again.");
    }

    if (request == null
        || !hasText(request.currentPassword())
        || !hasText(request.newPassword())
        || !hasText(request.confirmPassword())) {
      throw new AccountRejection(Failure.INVALID_INPUT, "All password fields are required.");
    }

    if (!request.newPassword().equals(request.confirmPassword())) {
      throw new AccountRejection(Failure.INVALID_INPUT, "New passwords do not match.");
    }

    if (!NewPasswordPolicy.accepts(request.newPassword())) {
      throw new AccountRejection(Failure.INVALID_INPUT, NewPasswordPolicy.LENGTH_MESSAGE);
    }

    if (!passwordHashes.matches(request.currentPassword(), credentials.passwordHash())) {
      throw new AccountRejection(Failure.INVALID_INPUT, "Current password is incorrect.");
    }

    credentialsFacade.rotatePassword(ownerId, passwordHashes.encode(request.newPassword()));
  }

  private static boolean hasText(String value) {
    return value != null && !value.isBlank();
  }

  public record PasswordChange(String currentPassword, String newPassword, String confirmPassword) {
    @Override
    public String toString() {
      return "PasswordChange[redacted]";
    }
  }
}
