package com.fintechapp.fintech_api.useraccount.infrastructure.web;

import com.fintechapp.fintech_api.dto.auth.*;
import com.fintechapp.fintech_api.dto.common.ApiMessageResponse;
import com.fintechapp.fintech_api.useraccount.application.AccountAuthentication.Rejected;
import com.fintechapp.fintech_api.useraccount.application.AccountAuthentication.Session;
import com.fintechapp.fintech_api.useraccount.application.api.PasswordRecovery;
import com.fintechapp.fintech_api.useraccount.domain.EmailAddress;
import com.fintechapp.fintech_api.useraccount.domain.NewPasswordPolicy;
import java.util.function.Supplier;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class AuthWebMapper {
  private AuthWebMapper() {}

  public static ApiMessageResponse resetResponse(PasswordRecovery.Result result) {
    return switch (result) {
      case INVALID_CODE ->
          throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST, "Invalid or expired reset code. Please request a new code.");
      case VERIFIED -> new ApiMessageResponse(true, "Code verified.");
      case REQUIRED ->
          throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New passwords are required.");
      case LENGTH ->
          throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST, NewPasswordPolicy.LENGTH_MESSAGE);
      case MISMATCH ->
          throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match.");
      case RESET -> new ApiMessageResponse(true, "Password reset successful.");
    };
  }

  public static ResponseStatusException limited() {
    return new ResponseStatusException(
        HttpStatus.TOO_MANY_REQUESTS, "Too many recovery requests. Please try again later.");
  }

  public static EmailAddress emailAddress(String rawEmail) {
    try {
      return new EmailAddress(rawEmail);
    } catch (IllegalArgumentException invalid) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, invalid.getMessage());
    }
  }

  public static LoginData loginData(Session session) {
    return new LoginData(UserWebMapper.toResponse(session.profile()), session.token());
  }

  public static <T> T execute(Supplier<T> operation) {
    try {
      return operation.get();
    } catch (Rejected rejection) {
      throw translate(rejection);
    }
  }

  public static ResponseStatusException translate(Rejected rejection) {
    HttpStatus status =
        switch (rejection.failure()) {
          case INVALID_INPUT -> HttpStatus.BAD_REQUEST;
          case GOOGLE_DENIED -> HttpStatus.UNAUTHORIZED;
          case CONFLICT -> HttpStatus.CONFLICT;
        };
    return new ResponseStatusException(status, rejection.getMessage());
  }
}
