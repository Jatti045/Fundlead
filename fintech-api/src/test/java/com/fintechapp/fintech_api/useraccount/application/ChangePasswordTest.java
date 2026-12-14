package com.fintechapp.fintech_api.useraccount.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.fintechapp.fintech_api.useraccount.application.AccountRejection.Failure;
import com.fintechapp.fintech_api.useraccount.application.ChangePassword.PasswordChange;
import com.fintechapp.fintech_api.useraccount.application.ports.AccountCredentialsFacade;
import com.fintechapp.fintech_api.useraccount.application.ports.UserPasswordHashes;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ChangePasswordTest {
  private final AccountCredentialsFacade credentials = mock(AccountCredentialsFacade.class);
  private final UserPasswordHashes passwords = mock(UserPasswordHashes.class);
  private final ChangePassword changePassword = new ChangePassword(credentials, passwords);

  @Test
  void afterVerifyingCurrentPasswordRotatesTheCredentialThroughTheFacade() {
    var actor = new AccountActor("owner", 2);
    when(credentials.lockCredentials("owner"))
        .thenReturn(Optional.of(new AccountCredentialsFacade.Credentials(2, "stored-hash")));
    when(passwords.matches("old-password", "stored-hash")).thenReturn(true);
    when(passwords.encode("new-password")).thenReturn("new-hash");

    changePassword.execute(
        actor, new PasswordChange("old-password", "new-password", "new-password"));

    var calls = inOrder(credentials, passwords);
    calls.verify(credentials).lockCredentials("owner");
    calls.verify(passwords).matches("old-password", "stored-hash");
    calls.verify(passwords).encode("new-password");
    calls.verify(credentials).rotatePassword("owner", "new-hash");
  }

  @Test
  void staleSessionCannotReachPasswordVerification() {
    when(credentials.lockCredentials("owner"))
        .thenReturn(Optional.of(new AccountCredentialsFacade.Credentials(2, "stored-hash")));

    var rejected =
        assertThrows(
            AccountRejection.class,
            () ->
                changePassword.execute(
                    new AccountActor("owner", 1), new PasswordChange("old", "new", "new")));

    assertEquals(Failure.SESSION_REVOKED, rejected.failure());
    verifyNoInteractions(passwords);
    verify(credentials, never()).rotatePassword(anyString(), anyString());
  }
}
