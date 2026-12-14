package com.fintechapp.fintech_api.useraccount.application.ports;

import java.time.Instant;
import java.util.Optional;

/** Account profile queries. */
public interface UserAccounts {
  Optional<Profile> findProfile(String ownerId);

  record Profile(
      String id,
      String username,
      String email,
      String profilePicture,
      String currency,
      boolean setupComplete,
      double expectedIncome,
      double actualIncome,
      Instant createdAt,
      Instant updatedAt) {}
}
