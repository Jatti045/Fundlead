package com.fintechapp.fintech_api.useraccount.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.fintechapp.fintech_api.useraccount.application.api.PasswordRecovery.Result;
import com.fintechapp.fintech_api.useraccount.application.ports.*;
import com.fintechapp.fintech_api.useraccount.domain.RecoveryChallenge;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class RecoveryUseCasesTest {
  private final PasswordRecoveryAccounts accounts = mock(PasswordRecoveryAccounts.class);
  private final PasswordRecoveryAccounts.LockedAccount account =
      mock(PasswordRecoveryAccounts.LockedAccount.class);
  private final UserPasswordHashes hashes = mock(UserPasswordHashes.class);
  private final RecoveryNotifications notifications = mock(RecoveryNotifications.class);
  private final ResetPassword reset =
      new ResetPassword(new VerifyResetCode(accounts, hashes), hashes);
  private final String email = "test@example.com";

  private PasswordRecoveryAccounts.StoredChallenge challenge() {
    var token =
        new PasswordRecoveryAccounts.StoredChallenge(
            "id", "hash", new RecoveryChallenge(Instant.now(), Instant.now().plusSeconds(900), 0));
    when(accounts.lockEligible(email)).thenReturn(Optional.of(account));
    when(account.latestChallenge()).thenReturn(Optional.of(token));
    return token;
  }

  @Test
  void wrongCodeRecordsFailureWithoutChangingCredentials() {
    var token = challenge();
    assertEquals(Result.INVALID_CODE, reset.execute(email, "wrong", false, "sample1", "sample1"));
    verify(account).recordFailure(eq(token), argThat(state -> state.failedAttempts() == 1));
    verify(account, never()).resetPasswordAndConsume(any());
  }

  @Test
  void onlyValidFinalResetConsumesTheCode() {
    challenge();
    when(hashes.matches("correct", "hash")).thenReturn(true);
    assertEquals(Result.VERIFIED, reset.execute(email, "correct", true, null, null));
    assertEquals(Result.MISMATCH, reset.execute(email, "correct", false, "sample1", "sample2"));
    verify(account, never()).resetPasswordAndConsume(any());
    when(hashes.encode("sample1")).thenReturn("new-hash");
    assertEquals(Result.RESET, reset.execute(email, "correct", false, "sample1", "sample1"));
    verify(account).resetPasswordAndConsume("new-hash");
  }

  @Test
  void cooldownSuppressesMailAndReplacement() {
    challenge();
    new RequestPasswordReset(accounts, hashes, notifications, () -> "123456").issueCode(email);
    verify(hashes).encode("123456");
    verify(account, never()).replaceChallenge(any(), any());
    verifyNoInteractions(notifications);
  }

  @Test
  void deliveryIsRequestedOnlyAfterStorage() {
    when(accounts.lockEligible(email)).thenReturn(Optional.of(account));
    when(hashes.encode("123456")).thenReturn("hash");
    new RequestPasswordReset(accounts, hashes, notifications, () -> "123456").issueCode(email);
    var order = inOrder(account, notifications);
    order.verify(account).replaceChallenge(eq("hash"), any());
    order.verify(notifications).sendAfterCommit(email, "123456");
  }
}
