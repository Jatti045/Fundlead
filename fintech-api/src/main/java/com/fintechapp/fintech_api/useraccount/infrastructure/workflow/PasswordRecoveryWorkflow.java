package com.fintechapp.fintech_api.useraccount.infrastructure.workflow;

import com.fintechapp.fintech_api.useraccount.application.RecoveryRateLimits;
import com.fintechapp.fintech_api.useraccount.application.RecoveryRateLimits.Admission;
import com.fintechapp.fintech_api.useraccount.application.RequestPasswordReset;
import com.fintechapp.fintech_api.useraccount.application.ResetPassword;
import com.fintechapp.fintech_api.useraccount.application.api.PasswordRecovery;
import com.fintechapp.fintech_api.useraccount.domain.EmailAddress;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class PasswordRecoveryWorkflow implements PasswordRecovery {
  private final TransactionTemplate tx;
  private final RecoveryRateLimits limits;
  private final RequestPasswordReset requests;
  private final ResetPassword reset;

  public PasswordRecoveryWorkflow(
      PlatformTransactionManager manager,
      RecoveryRateLimits limits,
      RequestPasswordReset requests,
      ResetPassword reset) {
    tx = new TransactionTemplate(manager);
    this.limits = limits;
    this.requests = requests;
    this.reset = reset;
  }

  public void request(EmailAddress email, String source) {
    var admission = tx.execute(status -> limits.request(email.value(), source));
    if (admission == Admission.DENY) throw new Limited();
    if (admission == Admission.ACCEPT)
      tx.executeWithoutResult(status -> requests.issueCode(email.value()));
  }

  public Result verify(
      EmailAddress email,
      String source,
      String otp,
      boolean verifyOnly,
      String password,
      String confirmation) {
    if (!Boolean.TRUE.equals(tx.execute(status -> limits.checkVerification(email.value(), source))))
      throw new Limited();
    // Returning expected failures commits attempts. Unexpected failures still roll back.
    return tx.execute(
        status -> reset.execute(email.value(), otp, verifyOnly, password, confirmation));
  }
}
