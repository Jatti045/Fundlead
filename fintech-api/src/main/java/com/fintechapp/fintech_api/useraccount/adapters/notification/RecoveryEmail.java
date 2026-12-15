package com.fintechapp.fintech_api.useraccount.adapters.notification;

import com.fintechapp.fintech_api.service.EmailService;
import com.fintechapp.fintech_api.useraccount.application.ports.RecoveryNotifications;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class RecoveryEmail implements RecoveryNotifications {
  private static final Logger logger = LoggerFactory.getLogger(RecoveryEmail.class);
  private final EmailService email;
  private final TaskExecutor emailExecutor;

  public RecoveryEmail(
      EmailService email, @Qualifier("recoveryEmailExecutor") TaskExecutor executor) {
    this.email = email;
    this.emailExecutor = executor;
  }

  public void sendAfterCommit(String normalizedEmail, String otp) {
    TransactionSynchronizationManager.registerSynchronization(
        new TransactionSynchronization() {
          @Override
          public void afterCommit() {
            try {
              emailExecutor.execute(() ->
                  email.sendEmail(
                      normalizedEmail,
                      "Password reset code",
                      "Your password reset code is: " + otp + ". It expires in 15 minutes."));
            } catch (TaskRejectedException exception) {
              // Never disclose account eligibility through queue pressure.
              logger.warn("Recovery email queue is full");
            }
          }
        });
  }
}
