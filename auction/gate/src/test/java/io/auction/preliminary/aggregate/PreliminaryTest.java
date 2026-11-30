package io.auction.preliminary.aggregate;

import io.auction.preliminary.command.CreatePreliminary;
import io.auction.preliminary.command.ExpireSecret;
import io.auction.preliminary.command.ReissuePreliminarySecret;
import io.auction.preliminary.command.VerifyPreliminary;
import io.auction.preliminary.exception.EmailAlreadyVerifiedException;
import io.auction.preliminary.exception.InvalidSecretException;
import io.auction.preliminary.exception.SecretExpiredException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PreliminaryTest {

  @Test
  @DisplayName("CreatePreliminary 커맨드로 Preliminary 인스턴스 생성")
  void constructor_CreatePreliminary_Success() {
    CreatePreliminary command = new CreatePreliminary("test@example.com", "Tester", "pre1");
    Preliminary preliminary = new Preliminary(command);

    assertEquals("pre1", preliminary.getPreliminaryId());
    assertEquals("test@example.com", preliminary.getEmail());
    assertEquals("Tester", preliminary.getName());
    assertNotNull(preliminary.getSecret());
    assertEquals(SecretState.Ready, preliminary.getSecret().getState());
  }

  @Test
  @DisplayName("인증코드 검증 성공 시 상태가 Verified로 변경됨")
  void verifySecret_ValidSecret_ChangesStateToVerified() {
    CreatePreliminary createCommand = new CreatePreliminary("test@example.com", "Tester", "pre1");
    Preliminary preliminary = new Preliminary(createCommand);
    String secretValue = preliminary.getSecret().getValue();

    VerifyPreliminary verifyCommand = new VerifyPreliminary("test@example.com", secretValue);
    preliminary.verifySecret(verifyCommand);

    assertEquals(SecretState.Verified, preliminary.getSecret().getState());
  }

  @Test
  @DisplayName("틀린 인증코드로 검증 시 InvalidSecretException 발생")
  void verifySecret_InvalidSecret_ThrowsException() {
    CreatePreliminary createCommand = new CreatePreliminary("test@example.com", "Tester", "pre1");
    Preliminary preliminary = new Preliminary(createCommand);

    VerifyPreliminary verifyCommand = new VerifyPreliminary("test@example.com", "000000");

    assertThrows(InvalidSecretException.class, () -> preliminary.verifySecret(verifyCommand));
  }

  @Test
  @DisplayName("이미 검증된 경우 다시 검증 시 EmailAlreadyVerifiedException 발생")
  void verifySecret_AlreadyVerified_ThrowsException() {
    CreatePreliminary createCommand = new CreatePreliminary("test@example.com", "Tester", "pre1");
    Preliminary preliminary = new Preliminary(createCommand);
    String secretValue = preliminary.getSecret().getValue();

    VerifyPreliminary verifyCommand = new VerifyPreliminary("test@example.com", secretValue);
    preliminary.verifySecret(verifyCommand);

    assertThrows(EmailAlreadyVerifiedException.class, () -> preliminary.verifySecret(verifyCommand));
  }

  @Test
  @DisplayName("만료된 인증코드 검증 시 SecretExpiredException 발생")
  void verifySecret_ExpiredSecret_ThrowsException() {
    CreatePreliminary createCommand = new CreatePreliminary("test@example.com", "Tester", "pre1");
    Preliminary preliminary = new Preliminary(createCommand);
    // 만료 시간 강제 설정 (과거 시간)
    preliminary.getSecret().setExpireTime(System.currentTimeMillis() - 1000);

    VerifyPreliminary verifyCommand = new VerifyPreliminary("test@example.com", preliminary.getSecret().getValue());

    assertThrows(SecretExpiredException.class, () -> preliminary.verifySecret(verifyCommand));
  }

  @Test
  @DisplayName("인증코드 재발급 시 새로운 인증코드 생성 및 상태가 Ready로 설정됨")
  void reissueSecret_CreatesNewSecret() {
    CreatePreliminary createCommand = new CreatePreliminary("test@example.com", "Tester", "pre1");
    Preliminary preliminary = new Preliminary(createCommand);
    preliminary.getSecret().setState(SecretState.Verified);
    String oldSecretValue = preliminary.getSecret().getValue();

    ReissuePreliminarySecret resendCommand = new ReissuePreliminarySecret("test@example.com");
    preliminary.reissueSecret(resendCommand);

    assertNotEquals(oldSecretValue, preliminary.getSecret().getValue());
    assertEquals(SecretState.Ready, preliminary.getSecret().getState());
  }

  @Test
  @DisplayName("인증코드 만료 처리 시 상태가 Expired로 변경됨")
  void expireSecret_ChangesStateToExpired() {
    CreatePreliminary createCommand = new CreatePreliminary("test@example.com", "Tester", "pre1");
    Preliminary preliminary = new Preliminary(createCommand);

    ExpireSecret expireCommand = new ExpireSecret("pre1");
    preliminary.expireSecret(expireCommand);

    assertEquals(SecretState.Expired, preliminary.getSecret().getState());
  }
}
