package com.fintechapp.fintech_api.useraccount.adapters.persistence;

import com.fintechapp.fintech_api.useraccount.application.ports.RecoveryBuckets;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class JdbcRecoveryBuckets implements RecoveryBuckets {
  private final JdbcTemplate jdbc;

  public JdbcRecoveryBuckets(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  public boolean consume(String scope, String identity, int limit, int seconds, int cooldown) {
    if (identity == null || identity.isBlank())
      throw new IllegalArgumentException("Recovery source is required");
    String key = bucketKey(scope, identity);
    // The conflict update locks the bucket. No separate check-then-increment race.
    // Denied calls do not slide the window or extend the resend cooldown.
    // With no cooldown, permit concurrent statements regardless of arrival order.
    return !jdbc.queryForList(
            """
            WITH moment AS MATERIALIZED (SELECT clock_timestamp() AS captured_at)
            INSERT INTO password_recovery_limits(bucket_key, window_started_at, request_count, next_allowed_at)
            SELECT ?, captured_at, 1, captured_at + (? * INTERVAL '1 second') FROM moment WHERE TRUE
            ON CONFLICT (bucket_key) DO UPDATE SET
                window_started_at = CASE WHEN password_recovery_limits.window_started_at <= EXCLUDED.window_started_at - (? * INTERVAL '1 second')
                    THEN EXCLUDED.window_started_at ELSE password_recovery_limits.window_started_at END,
                request_count = CASE WHEN password_recovery_limits.window_started_at <= EXCLUDED.window_started_at - (? * INTERVAL '1 second')
                    THEN 1 ELSE password_recovery_limits.request_count + 1 END,
                next_allowed_at = EXCLUDED.next_allowed_at
            WHERE (? = 0 OR password_recovery_limits.next_allowed_at <= EXCLUDED.window_started_at)
              AND (password_recovery_limits.window_started_at <= EXCLUDED.window_started_at - (? * INTERVAL '1 second')
                   OR password_recovery_limits.request_count < ?)
            RETURNING bucket_key
            """,
            String.class,
            key,
            cooldown,
            seconds,
            seconds,
            cooldown,
            seconds,
            limit)
        .isEmpty();
  }

  public static String bucketKey(String scope, String identity) {
    try {
      return scope
          + ":"
          + HexFormat.of()
              .formatHex(
                  MessageDigest.getInstance("SHA-256")
                      .digest(identity.getBytes(StandardCharsets.UTF_8)));
    } catch (java.security.NoSuchAlgorithmException impossible) {
      throw new IllegalStateException(impossible);
    }
  }

  @Scheduled(fixedDelay = 3600000, initialDelay = 3600000)
  public void removeExpiredBuckets() {
    jdbc.update(
        """
        DELETE FROM password_recovery_limits
        WHERE window_started_at < clock_timestamp() - INTERVAL '2 hours' AND bucket_key IN (
            SELECT bucket_key FROM password_recovery_limits
            WHERE window_started_at < clock_timestamp() - INTERVAL '2 hours'
            ORDER BY window_started_at LIMIT 1000)
        """);
  }
}
