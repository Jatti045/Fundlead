package com.fintechapp.fintech_api.controller;

import static com.fintechapp.fintech_api.useraccount.infrastructure.web.AuthWebMapper.*;

import com.fintechapp.fintech_api.dto.auth.*;
import com.fintechapp.fintech_api.dto.common.ApiMessageResponse;
import com.fintechapp.fintech_api.dto.user.UserDataResponse;
import com.fintechapp.fintech_api.security.RecoveryClientSource;
import com.fintechapp.fintech_api.useraccount.application.AccountAuthentication.Rejected;
import com.fintechapp.fintech_api.useraccount.application.api.Authentication;
import com.fintechapp.fintech_api.useraccount.application.api.CurrentUser;
import com.fintechapp.fintech_api.useraccount.application.api.PasswordRecovery;
import com.fintechapp.fintech_api.useraccount.infrastructure.web.UserWebMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final Authentication authentication;
  private final PasswordRecovery recovery;
  private final CurrentUser currentUser;
  private final RecoveryClientSource clientSource;

  public AuthController(
      Authentication authentication,
      PasswordRecovery recovery,
      CurrentUser currentUser,
      RecoveryClientSource clientSource) {
    this.authentication = authentication;
    this.recovery = recovery;
    this.currentUser = currentUser;
    this.clientSource = clientSource;
  }

  @PostMapping("/google")
  public GoogleAuthResponse googleAuth(@RequestBody GoogleAuthRequest request) {
    if (request == null || !StringUtils.hasText(request.idToken()))
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    try {
      return new GoogleAuthResponse(
          true, "Login successful.", loginData(authentication.google(request.idToken())));
    } catch (Authentication.InvalidToken invalid) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid ID token.");
    } catch (Rejected rejection) {
      throw translate(rejection);
    }
  }

  @PostMapping({"/register", "/signup"})
  @ResponseStatus(HttpStatus.CREATED)
  public UserDataResponse signup(@Valid @RequestBody SignupRequest request) {

    if (request == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "All fields are required.");
    }
    var email = emailAddress(request.email());
    var profile =
        execute(() ->
            authentication.register(
                email, request.username(), request.password(), request.confirmPassword()));
    return new UserDataResponse(
        true, "User created successfully.", UserWebMapper.toResponse(profile));
  }

  @PostMapping("/login")
  public LoginResponse login(@Valid @RequestBody LoginRequest request) {

    if (request == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and password are required.");
    }
    var email = emailAddress(request.email());
    return new LoginResponse(
        true,
        "Login successful.",
        loginData(execute(() -> authentication.login(email, request.password()))));
  }

  @PostMapping("/forgot-password")
  public ApiMessageResponse forgotPassword(
      @Valid @RequestBody ForgotPasswordRequest request, HttpServletRequest httpRequest) {
    try {
      recovery.request(emailAddress(request.email()), clientSource.resolve(httpRequest));
    } catch (PasswordRecovery.Limited denied) {
      throw limited();
    }
    return new ApiMessageResponse(
        true, "If an eligible account exists, a reset code will be sent to its email.");
  }

  @PostMapping("/reset-password")
  public ApiMessageResponse resetPassword(
      @Valid @RequestBody ResetPasswordRequest request, HttpServletRequest httpRequest) {
    try {
      return resetResponse(
          recovery.verify(
              emailAddress(request.email()),
              clientSource.resolve(httpRequest),
              request.otp(),
              request.isVerifyOnly(),
              request.newPassword(),
              request.confirmPassword()));
    } catch (PasswordRecovery.Limited denied) {
      throw limited();
    }
  }

  @GetMapping("/me")
  public UserDataResponse getCurrentUser(
      @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {
    var profile =
        UserWebMapper.execute(
            () -> currentUser.getCurrentUser(UserWebMapper.actor(authenticatedUser)));
    return new UserDataResponse(
        true, "Current user fetched successfully.", UserWebMapper.toResponse(profile));
  }
}
