package com.fintechapp.fintech_api.useraccount.infrastructure.configuration;

import com.fintechapp.fintech_api.profilepicture.application.api.ProfileImageStorage;
import com.fintechapp.fintech_api.security.JwtService;
import com.fintechapp.fintech_api.service.FinancialCacheInvalidator;
import com.fintechapp.fintech_api.useraccount.application.AccountAuthentication;
import com.fintechapp.fintech_api.useraccount.application.ChangePassword;
import com.fintechapp.fintech_api.useraccount.application.RecoveryRateLimits;
import com.fintechapp.fintech_api.useraccount.application.RequestPasswordReset;
import com.fintechapp.fintech_api.useraccount.application.ResetPassword;
import com.fintechapp.fintech_api.useraccount.application.UserApplicationService;
import com.fintechapp.fintech_api.useraccount.application.VerifyIdentity;
import com.fintechapp.fintech_api.useraccount.application.VerifyResetCode;
import com.fintechapp.fintech_api.useraccount.application.ports.AccountCredentialsFacade;
import com.fintechapp.fintech_api.useraccount.application.ports.AccountDeletion;
import com.fintechapp.fintech_api.useraccount.application.ports.AuthenticationAccounts;
import com.fintechapp.fintech_api.useraccount.application.ports.IdentityVerifier;
import com.fintechapp.fintech_api.useraccount.application.ports.PasswordRecoveryAccounts;
import com.fintechapp.fintech_api.useraccount.application.ports.RecoveryBuckets;
import com.fintechapp.fintech_api.useraccount.application.ports.RecoveryNotifications;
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

  @Bean
  VerifyIdentity verifyIdentity(IdentityVerifier verifier) {
    return new VerifyIdentity(verifier);
  }

  @Bean
  RecoveryRateLimits recoveryRateLimits(RecoveryBuckets buckets) {
    return new RecoveryRateLimits(buckets);
  }

  @Bean
  RequestPasswordReset requestPasswordReset(
      PasswordRecoveryAccounts accounts,
      UserPasswordHashes hashes,
      RecoveryNotifications notifications) {
    var random = new java.security.SecureRandom();
    return new RequestPasswordReset(
        accounts,
        hashes,
        notifications,
        () -> String.format(java.util.Locale.ROOT, "%06d", random.nextInt(1_000_000)));
  }

  @Bean
  ResetPassword resetPassword(PasswordRecoveryAccounts accounts, UserPasswordHashes hashes) {
    return new ResetPassword(new VerifyResetCode(accounts, hashes), hashes);
  }
}
