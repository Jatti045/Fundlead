package com.fintechapp.fintech_api.useraccount.infrastructure.configuration;

import com.fintechapp.fintech_api.profilepicture.application.api.ProfileImageStorage;
import com.fintechapp.fintech_api.security.JwtService;
import com.fintechapp.fintech_api.service.FinancialCacheInvalidator;
import com.fintechapp.fintech_api.useraccount.application.AccountAuthentication;
import com.fintechapp.fintech_api.useraccount.application.ChangePassword;
import com.fintechapp.fintech_api.useraccount.application.UserApplicationService;
import com.fintechapp.fintech_api.useraccount.application.ports.AccountCredentialsFacade;
import com.fintechapp.fintech_api.useraccount.application.ports.AccountDeletion;
import com.fintechapp.fintech_api.useraccount.application.ports.AuthenticationAccounts;
import com.fintechapp.fintech_api.useraccount.application.ports.UserAccounts;
import com.fintechapp.fintech_api.useraccount.application.ports.UserFinancialViews;
import com.fintechapp.fintech_api.useraccount.application.ports.UserPasswordHashes;
import com.fintechapp.fintech_api.useraccount.application.ports.UserProfileImages;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UserAccountConfiguration {
  @Bean
  UserApplicationService userApplicationService(
      UserAccounts accounts,
      AccountDeletion deletion,
      ProfileImageStorage images,
      UserProfileImages profiles,
      UserFinancialViews financialViews) {
    return new UserApplicationService(accounts, deletion, images, profiles, financialViews);
  }

  @Bean
  ChangePassword changePassword(
      AccountCredentialsFacade credentials, UserPasswordHashes passwords) {
    return new ChangePassword(credentials, passwords);
  }

  @Bean
  AccountAuthentication accountAuthentication(
      AuthenticationAccounts accounts, UserPasswordHashes passwords, JwtService jwt) {
    return new AccountAuthentication(accounts, passwords, jwt::generateToken);
  }

  @Bean
  UserPasswordHashes userPasswordHashes(PasswordEncoder encoder) {
    return new UserPasswordHashes() {
      @Override
      public boolean matches(String password, String passwordHash) {
        return encoder.matches(password, passwordHash);
      }

      @Override
      public String encode(String password) {
        return encoder.encode(password);
      }
    };
  }

  @Bean
  UserFinancialViews userFinancialViews(FinancialCacheInvalidator cache) {
    return cache::evictFinancialDataAfterCommit;
  }
}
