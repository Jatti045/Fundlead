package com.fintechapp.fintech_api.useraccount.application.ports;

public interface RecoveryBuckets {
  boolean consume(String scope, String identity, int limit, int seconds, int cooldown);
}
