package com.fintechapp.fintech_api.useraccount.application.api;

import com.fintechapp.fintech_api.useraccount.application.AccountAuthentication.Session;
import com.fintechapp.fintech_api.useraccount.application.ports.UserAccounts.Profile;
import com.fintechapp.fintech_api.useraccount.domain.EmailAddress;

public interface Authentication {
  Profile register(EmailAddress email, String username, String password, String confirmation);

  Session login(EmailAddress email, String password);

  Session google(String token);

  final class InvalidToken extends RuntimeException {}
}
