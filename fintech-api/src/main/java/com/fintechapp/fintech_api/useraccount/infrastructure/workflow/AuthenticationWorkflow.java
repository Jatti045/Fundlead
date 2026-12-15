package com.fintechapp.fintech_api.useraccount.infrastructure.workflow;

import com.fintechapp.fintech_api.useraccount.application.AccountAuthentication;
import com.fintechapp.fintech_api.useraccount.application.AccountAuthentication.Session;
import com.fintechapp.fintech_api.useraccount.application.VerifyIdentity;
import com.fintechapp.fintech_api.useraccount.application.api.Authentication;
import com.fintechapp.fintech_api.useraccount.application.ports.UserAccounts.Profile;
import com.fintechapp.fintech_api.useraccount.domain.EmailAddress;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class AuthenticationWorkflow implements Authentication {
  private final AccountAuthentication accounts;
  private final VerifyIdentity identities;
  private final TransactionTemplate tx;

  public AuthenticationWorkflow(
      AccountAuthentication accounts,
      VerifyIdentity identities,
      PlatformTransactionManager manager) {
    this.accounts = accounts;
    this.identities = identities;
    tx = new TransactionTemplate(manager);
  }

  public Profile register(
      EmailAddress email, String username, String password, String confirmation) {
    return tx.execute(status -> accounts.register(email, username, password, confirmation));
  }

  public Session login(EmailAddress email, String password) {
    return tx.execute(status -> accounts.login(email, password));
  }

  public Session google(String token) {
    var verified = identities.execute(token);
    return tx.execute(status -> accounts.loginWithGoogle(verified));
  }
}
