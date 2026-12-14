package com.fintechapp.fintech_api.useraccount.adapters.persistence;

import com.fintechapp.fintech_api.repository.PasswordResetTokenRepository;
import com.fintechapp.fintech_api.repository.UserRepository;
import com.fintechapp.fintech_api.useraccount.application.ports.AccountCredentialsFacade;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class JpaAccountCredentialsFacade implements AccountCredentialsFacade {
  private final UserRepository users;
  private final PasswordResetTokenRepository resetTokens;

  public JpaAccountCredentialsFacade(
      UserRepository users, PasswordResetTokenRepository resetTokens) {
    this.users = users;
    this.resetTokens = resetTokens;
  }

  @Override
  @Transactional(propagation = Propagation.MANDATORY)
  public Optional<Credentials> lockCredentials(String ownerId) {
    return users
        .findByIdForUpdate(ownerId)
        .map(
            user -> new Credentials(user.getSessionVersion(), users.findPasswordHashById(ownerId)));
  }

  @Override
  @Transactional(propagation = Propagation.MANDATORY)
  public void rotatePassword(String ownerId, String passwordHash) {
    users.replacePasswordAndRevokeSessions(ownerId, passwordHash);
    resetTokens.deleteByUser_Id(ownerId);
  }
}
