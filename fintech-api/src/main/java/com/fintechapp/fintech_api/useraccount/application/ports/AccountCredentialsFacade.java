package com.fintechapp.fintech_api.useraccount.application.ports;

import java.util.Optional;

/** Accounts' credential storage boundary. Both operations join the caller's transaction. */
public interface AccountCredentialsFacade {
  /** Holds the owner's write lock until transaction completion. */
  Optional<Credentials> lockCredentials(String ownerId);

  /**
   * Under that lock, atomically replaces the hash, revokes sessions and clears reset challenges.
   */
  void rotatePassword(String ownerId, String passwordHash);

  record Credentials(long sessionVersion, String passwordHash) {
    @Override
    public String toString() {
      return "Credentials[redacted]";
    }
  }
}
