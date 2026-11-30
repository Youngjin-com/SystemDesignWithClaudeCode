package io.auction.preliminary.command;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CreatePreliminaryTest {

    @Test
    @DisplayName("유효한 이메일과 이름이 있으면 validate 성공")
    void validate_Success() {
        CreatePreliminary command = new CreatePreliminary("test@example.com", "Tester", null);
        assertDoesNotThrow(command::validate);
    }

    @Test
    @DisplayName("이메일 형식이 유효하지 않으면 IllegalArgumentException 발생")
    void validate_InvalidEmail_ThrowsException() {
        CreatePreliminary command = new CreatePreliminary("invalid-email", "Tester", null);
        assertThrows(IllegalArgumentException.class, command::validate);
    }

    @Test
    @DisplayName("이름이 빈 문자열이면 IllegalArgumentException 발생")
    void validate_EmptyName_ThrowsException() {
        CreatePreliminary command = new CreatePreliminary("test@example.com", "", null);
        assertThrows(IllegalArgumentException.class, command::validate);
    }

    @Test
    @DisplayName("이름이 null이면 IllegalArgumentException 발생")
    void validate_NullName_ThrowsException() {
        CreatePreliminary command = new CreatePreliminary("test@example.com", null, null);
        assertThrows(IllegalArgumentException.class, command::validate);
    }
}
