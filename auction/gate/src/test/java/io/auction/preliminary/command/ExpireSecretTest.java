package io.auction.preliminary.command;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ExpireSecretTest {

  @Test
  @DisplayName("preliminaryId가 존재하면 validate 성공")
  void validate_Success() {
    ExpireSecret command = new ExpireSecret("pre12345");
    assertDoesNotThrow(command::validate);
  }

  @Test
  @DisplayName("preliminaryId가 null이면 IllegalArgumentException 발생")
  void validate_NullId_ThrowsException() {
    ExpireSecret command = new ExpireSecret(null);
    assertThrows(IllegalArgumentException.class, command::validate);
  }

  @Test
  @DisplayName("preliminaryId가 빈 문자열이면 IllegalArgumentException 발생")
  void validate_EmptyId_ThrowsException() {
    ExpireSecret command = new ExpireSecret("");
    assertThrows(IllegalArgumentException.class, command::validate);
  }

}
