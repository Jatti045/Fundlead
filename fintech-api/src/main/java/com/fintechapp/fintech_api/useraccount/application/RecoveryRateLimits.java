package com.fintechapp.fintech_api.useraccount.application;

import com.fintechapp.fintech_api.useraccount.application.ports.RecoveryBuckets;
import com.fintechapp.fintech_api.useraccount.domain.RecoveryChallenge;

public final class RecoveryRateLimits {
  private final RecoveryBuckets buckets;

  public RecoveryRateLimits(RecoveryBuckets buckets) {
    this.buckets = buckets;
  }

  public enum Admission {
    ACCEPT,
    SUPPRESS,
    DENY
  }

  public Admission request(String email, String source) {
    if (!buckets.consume("request-source", source, 20, 3600, 0)) return Admission.DENY;
    return buckets.consume(
            "request-account", email, 5, 3600, RecoveryChallenge.RESEND_COOLDOWN_SECONDS)
        ? Admission.ACCEPT
        : Admission.SUPPRESS;
  }

  public boolean checkVerification(String email, String source) {
    return buckets.consume("verify-source", source, 100, 900, 0)
        && buckets.consume("verify-account", email, 20, 900, 0);
  }
}
