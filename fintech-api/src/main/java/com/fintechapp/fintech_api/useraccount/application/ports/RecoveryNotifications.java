package com.fintechapp.fintech_api.useraccount.application.ports;

public interface RecoveryNotifications {
  void sendAfterCommit(String email, String code);
}
