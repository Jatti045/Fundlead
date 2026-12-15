package com.fintechapp.fintech_api.useraccount.application;

import com.fintechapp.fintech_api.profilepicture.application.api.ProfileImageStorage;
import com.fintechapp.fintech_api.profilepicture.application.api.ProfilePicturePolicy;
import com.fintechapp.fintech_api.profilepicture.application.api.ProfilePictureUpload;
import com.fintechapp.fintech_api.profilepicture.application.api.UpdatedProfilePicture;
import com.fintechapp.fintech_api.useraccount.application.AccountRejection.Failure;
import com.fintechapp.fintech_api.useraccount.application.api.CurrentUser;
import com.fintechapp.fintech_api.useraccount.application.ports.AccountDeletion;
import com.fintechapp.fintech_api.useraccount.application.ports.UserAccounts;
import com.fintechapp.fintech_api.useraccount.application.ports.UserFinancialViews;
import com.fintechapp.fintech_api.useraccount.application.ports.UserProfileImages;

public final class UserApplicationService implements CurrentUser {
  private static final System.Logger logger =
      System.getLogger(UserApplicationService.class.getName());

  private final UserAccounts accounts;
  private final AccountDeletion deletion;
  private final ProfileImageStorage imageStorage;
  private final UserProfileImages profileImages;
  private final UserFinancialViews financialViews;

  public UserApplicationService(
      UserAccounts accounts,
      AccountDeletion deletion,
      ProfileImageStorage imageStorage,
      UserProfileImages profileImages,
      UserFinancialViews financialViews) {
    this.accounts = accounts;
    this.deletion = deletion;
    this.imageStorage = imageStorage;
    this.profileImages = profileImages;
    this.financialViews = financialViews;
  }

  public UserAccounts.Profile getCurrentUser(AccountActor authenticatedUser) {
    return accounts
        .findProfile(AccountActor.requireOwner(authenticatedUser))
        .orElseThrow(() -> new AccountRejection(Failure.NOT_FOUND, "User not found."));
  }

  public void deleteAccount(String userId, AccountActor authenticatedUser) {
    requireSameUser(userId, authenticatedUser);
    var account =
        deletion
            .lock(userId)
            .orElseThrow(() -> new AccountRejection(Failure.NOT_FOUND, "User not found."));
    account.enqueueRemoteCleanup();
    account.removeOwnedData();
    account.removeAccount();
    financialViews.invalidateAfterCommit(userId);
  }

  public UpdatedProfilePicture uploadProfilePicture(
      String userId, ProfilePictureUpload file, AccountActor authenticatedUser) {
    requireSameUser(userId, authenticatedUser);
    ProfilePicturePolicy.validationError(file)
        .ifPresent(message -> {
          throw new AccountRejection(Failure.INVALID_INPUT, message);
        });
    if (!profileImages.ownerExists(userId)) {
      throw new AccountRejection(Failure.NOT_FOUND, "User not found.");
    }

    var uploaded = imageStorage.uploadProfileImage(file, userId);
    try {
      // Reload and lock after upload; no pre-upload User snapshot is written back.
      return profileImages.attach(userId, uploaded.url(), uploaded.publicId());
    } catch (RuntimeException failure) {
      try {
        profileImages.scheduleUnattachedCleanup(uploaded.publicId());
      } catch (RuntimeException cleanupFailure) {
        failure.addSuppressed(cleanupFailure);
        logger.log(
            System.Logger.Level.ERROR,
            "Could not persist cleanup for a failed profile image attachment");
      }
      throw failure;
    }
  }

  public UserAccounts.Profile deleteProfilePicture(String userId, AccountActor authenticatedUser) {
    requireSameUser(userId, authenticatedUser);
    return profileImages.remove(userId);
  }

  private void requireSameUser(String userId, AccountActor authenticatedUser) {
    if (!AccountActor.requireOwner(authenticatedUser).equals(userId)) {
      throw new AccountRejection(Failure.FORBIDDEN, "Forbidden");
    }
  }
}
