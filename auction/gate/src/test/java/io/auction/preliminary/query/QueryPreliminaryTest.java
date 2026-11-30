package io.auction.preliminary.query;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class QueryPreliminaryTest {

  @Test
  @DisplayName("preliminaryId가 존재하면 validate 성공")
  void validate_Success() {
    QueryPreliminary query = new QueryPreliminary("pre12345");
    assertDoesNotThrow(query::validate);
  }

  @Test
  @DisplayName("preliminaryId가 null이면 IllegalArgumentException 발생")
  void validate_NullId_ThrowsException() {
    QueryPreliminary query = new QueryPreliminary(null);
    assertThrows(IllegalArgumentException.class, query::validate);
  }

  @Test
  @DisplayName("preliminaryId가 빈 문자열이면 IllegalArgumentException 발생")
  void validate_EmptyId_ThrowsException() {
    QueryPreliminary query = new QueryPreliminary("");
    assertThrows(IllegalArgumentException.class, query::validate);
  }

}
