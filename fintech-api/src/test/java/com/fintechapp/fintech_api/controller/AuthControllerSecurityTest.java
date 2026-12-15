package com.fintechapp.fintech_api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fintechapp.fintech_api.config.SecurityConfig;
import com.fintechapp.fintech_api.security.JsonAuthenticationEntryPoint;
import com.fintechapp.fintech_api.security.JwtAuthenticationFilter;
import com.fintechapp.fintech_api.security.JwtService;
import com.fintechapp.fintech_api.useraccount.application.AccountActor;
import com.fintechapp.fintech_api.useraccount.application.AccountRejection;
import com.fintechapp.fintech_api.useraccount.application.AccountRejection.Failure;
import com.fintechapp.fintech_api.useraccount.application.ChangePassword.PasswordChange;
import com.fintechapp.fintech_api.useraccount.application.api.Authentication;
import com.fintechapp.fintech_api.useraccount.application.api.CurrentUser;
import com.fintechapp.fintech_api.useraccount.application.api.PasswordRecovery;
import com.fintechapp.fintech_api.useraccount.application.ports.UserAccounts.Profile;
import com.fintechapp.fintech_api.useraccount.infrastructure.workflow.UserWorkflow;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({AuthController.class, UserController.class})
@Import({
  com.fintechapp.fintech_api.security.RecoveryClientSource.class,
  SecurityConfig.class,
  JwtAuthenticationFilter.class,
  JsonAuthenticationEntryPoint.class,
  JwtService.class
})
@ImportAutoConfiguration({
  ServletWebSecurityAutoConfiguration.class,
  SecurityFilterAutoConfiguration.class
})
@TestPropertySource(properties = "app.jwt.secret-key=test-secret-key-test-secret-key-1234567890")
class AuthControllerSecurityTest {

  @org.springframework.beans.factory.annotation.Value("${app.jwt.secret-key}")
  private String signingKey;

  @MockitoBean private com.fintechapp.fintech_api.repository.UserRepository users;

  @Autowired private MockMvc mockMvc;

  @MockitoBean private Authentication authentication;
  @MockitoBean private PasswordRecovery recovery;

  @MockitoBean private UserWorkflow userWorkflow;

  @MockitoBean private CurrentUser currentUser;

  @Test
  void returnsUnauthorizedWhenTokenIsMissing() throws Exception {
    mockMvc
        .perform(get("/api/auth/me"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.message").value("No token provided."));
  }

  @Test
  void returnsUnauthorizedWhenTokenFormatIsInvalid() throws Exception {
    mockMvc
        .perform(get("/api/auth/me").header("Authorization", "Basic not-a-bearer-token"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.message").value("Invalid token format."));
  }

  @Test
  void returnsUnauthorizedWhenTokenIsInvalid() throws Exception {
    mockMvc
        .perform(get("/api/auth/me").header("Authorization", "Bearer not-a-valid-jwt"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.message").value("Invalid token."));
  }

  @Test
  void returnsUnauthorizedWhenTokenHasExpired() throws Exception {
    String expiredToken =
        createToken(
            "user-123",
            "user@example.com",
            Instant.now().minusSeconds(3600),
            Instant.now().minusSeconds(60));

    mockMvc
        .perform(get("/api/auth/me").header("Authorization", "Bearer " + expiredToken))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.message").value("Token has expired."));
  }

  @Test
  void returnsUnauthorizedWhenTokenPayloadIsInvalid() throws Exception {
    String invalidPayloadToken =
        createPayloadOnlyToken(
            "{\"email\":\"user@example.com\",\"iat\":1700000000,\"exp\":4700000000}");

    mockMvc
        .perform(get("/api/auth/me").header("Authorization", "Bearer " + invalidPayloadToken))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.message").value("Invalid token payload."));
  }

  @Test
  void returnsAuthenticatedUserWhenTokenIsValid() throws Exception {
    when(users.findSessionVersionById("user-123")).thenReturn(java.util.Optional.of(0L));
    when(currentUser.getCurrentUser(any()))
        .thenReturn(
            new Profile(
                "user-123",
                "James",
                "user@example.com",
                null,
                "USD",
                true,
                0.0,
                0.0,
                Instant.ofEpochSecond(1_700_000_000L),
                Instant.ofEpochSecond(1_700_003_600L)));

    String validToken =
        createToken(
            "user-123",
            "user@example.com",
            Instant.now().minusSeconds(60),
            Instant.now().plusSeconds(3600));

    mockMvc
        .perform(get("/api/auth/me").header("Authorization", "Bearer " + validToken))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true))
        .andExpect(jsonPath("$.data.id").value("user-123"))
        .andExpect(jsonPath("$.data.email").value("user@example.com"))
        .andExpect(jsonPath("$.data.username").value("James"));
  }

  @Test
  void handlesARevokedSessionAtThePasswordChangeBoundary() throws Exception {
    when(users.findSessionVersionById("user-123")).thenReturn(java.util.Optional.of(0L));
    var actor = new AccountActor("user-123", 0);
    var change = new PasswordChange("old-password", "new-password", "new-password");
    doThrow(
            new AccountRejection(
                Failure.SESSION_REVOKED, "Session has been revoked. Please sign in again."))
        .when(userWorkflow)
        .changePassword(actor, change);
    String validToken =
        createToken(
            "user-123",
            "user@example.com",
            Instant.now().minusSeconds(60),
            Instant.now().plusSeconds(3600));

    mockMvc
        .perform(
            patch("/api/users/me/password")
                .header("Authorization", "Bearer " + validToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "currentPassword": "old-password",
                      "newPassword": "new-password",
                      "confirmPassword": "new-password"
                    }
                    """))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.message").value("Session has been revoked. Please sign in again."));
    verify(userWorkflow).changePassword(actor, change);
  }

  private String createToken(String userId, String email, Instant issuedAt, Instant expiresAt)
      throws GeneralSecurityException {
    String payload =
        String.format(
            "{\"userId\":\"%s\",\"email\":\"%s\",\"iat\":%d,\"exp\":%d}",
            userId, email, issuedAt.getEpochSecond(), expiresAt.getEpochSecond());
    return createPayloadOnlyToken(payload);
  }

  private String createPayloadOnlyToken(String payloadJson) throws GeneralSecurityException {
    String header = base64UrlEncode("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
    String payload = base64UrlEncode(payloadJson);
    String signature = sign(header + "." + payload);
    return header + "." + payload + "." + signature;
  }

  private String sign(String value) throws GeneralSecurityException {
    Mac mac = Mac.getInstance("HmacSHA256");
    mac.init(new SecretKeySpec(signingKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
    return Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
  }

  private String base64UrlEncode(String value) {
    return Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(value.getBytes(StandardCharsets.UTF_8));
  }
}
