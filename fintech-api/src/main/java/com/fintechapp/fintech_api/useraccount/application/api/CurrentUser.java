package com.fintechapp.fintech_api.useraccount.application.api;

import com.fintechapp.fintech_api.useraccount.application.AccountActor;
import com.fintechapp.fintech_api.useraccount.application.ports.UserAccounts.Profile;

public interface CurrentUser {
  Profile getCurrentUser(AccountActor actor);
}
