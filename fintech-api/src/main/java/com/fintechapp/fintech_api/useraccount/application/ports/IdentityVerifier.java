package com.fintechapp.fintech_api.useraccount.application.ports;

import com.fintechapp.fintech_api.useraccount.application.AccountAuthentication.GoogleIdentity;
import java.util.Optional;

public interface IdentityVerifier {
  Optional<GoogleIdentity> verify(String token);

  final class Unavailable extends RuntimeException {
    public Unavailable(Throwable cause) {
      super("Identity verification unavailable", cause);
    }
  }
}
