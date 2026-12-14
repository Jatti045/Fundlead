package com.fintechapp.fintech_api.useraccount.infrastructure.web;

import com.fintechapp.fintech_api.dto.auth.AuthenticatedUser;
import com.fintechapp.fintech_api.dto.user.UserSummaryResponse;
import com.fintechapp.fintech_api.security.TokenAuthenticationException;
import com.fintechapp.fintech_api.useraccount.application.AccountActor;
import com.fintechapp.fintech_api.useraccount.application.AccountRejection;
import com.fintechapp.fintech_api.useraccount.application.ports.UserAccounts;
import java.util.function.Supplier;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class UserWebMapper {
  private UserWebMapper() {}

  public static UserSummaryResponse toResponse(UserAccounts.Profile user) {
    return new UserSummaryResponse(
        user.id(),
        user.username(),
        user.email(),
        user.profilePicture(),
        user.currency(),
        user.setupComplete(),
        user.expectedIncome(),
        user.actualIncome(),
        user.createdAt(),
        user.updatedAt());
  }

  public static AccountActor actor(AuthenticatedUser user) {
    return user == null ? null : new AccountActor(user.userId(), user.sessionVersion());
  }

  public static <T> T execute(Supplier<T> action) {
    try {
      return action.get();
    } catch (AccountRejection failure) {
      throw switch (failure.failure()) {
        case NOT_FOUND -> new ResponseStatusException(HttpStatus.NOT_FOUND, failure.getMessage());
        case INVALID_INPUT ->
            new ResponseStatusException(HttpStatus.BAD_REQUEST, failure.getMessage());
        case UNAUTHENTICATED ->
            new ResponseStatusException(HttpStatus.UNAUTHORIZED, failure.getMessage());
        case FORBIDDEN -> new ResponseStatusException(HttpStatus.FORBIDDEN, failure.getMessage());
        case SESSION_REVOKED ->
            new TokenAuthenticationException(HttpStatus.UNAUTHORIZED, failure.getMessage());
      };
    }
  }
}
