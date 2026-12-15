package com.fintechapp.fintech_api.useraccount.application;

import com.fintechapp.fintech_api.useraccount.application.api.Authentication.InvalidToken;
import com.fintechapp.fintech_api.useraccount.application.ports.IdentityVerifier;

public final class VerifyIdentity {
  private final IdentityVerifier verifier;

  public VerifyIdentity(IdentityVerifier verifier) {
    this.verifier = verifier;
  }

  public AccountAuthentication.GoogleIdentity execute(String token) {
    return verifier.verify(token).orElseThrow(InvalidToken::new);
  }
}
