package com.fintechapp.fintech_api.useraccount.infrastructure.workflow;

import com.fintechapp.fintech_api.profilepicture.application.api.ProfilePictureUpload;
import com.fintechapp.fintech_api.profilepicture.application.api.UpdatedProfilePicture;
import com.fintechapp.fintech_api.useraccount.application.AccountActor;
import com.fintechapp.fintech_api.useraccount.application.ChangePassword;
import com.fintechapp.fintech_api.useraccount.application.ChangePassword.PasswordChange;
import com.fintechapp.fintech_api.useraccount.application.UserApplicationService;
import com.fintechapp.fintech_api.useraccount.application.ports.UserAccounts.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Application entry point for user operations and their transaction boundaries. */
@Component
public class UserWorkflow {
  private final UserApplicationService users;
  private final ChangePassword passwords;

  public UserWorkflow(UserApplicationService users, ChangePassword passwords) {
    this.users = users;
    this.passwords = passwords;
  }

  public Profile getCurrentUser(AccountActor actor) {
    return users.getCurrentUser(actor);
  }

  @Transactional
  public void deleteAccount(String userId, AccountActor actor) {
    users.deleteAccount(userId, actor);
  }

  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  public UpdatedProfilePicture uploadProfilePicture(
      String userId, ProfilePictureUpload file, AccountActor actor) {
    return users.uploadProfilePicture(userId, file, actor);
  }

  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  public Profile deleteProfilePicture(String userId, AccountActor actor) {
    return users.deleteProfilePicture(userId, actor);
  }

  @Transactional
  public void changePassword(AccountActor actor, PasswordChange request) {
    passwords.execute(actor, request);
  }
}
