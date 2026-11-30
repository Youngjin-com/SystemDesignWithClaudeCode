package io.auction.user.stream;

import io.auction.preliminary.event.PreliminaryVerified;
import io.auction.user.aggregate.User;
import io.auction.user.query.QueryUser;
import io.auction.user.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
@Transactional
public class PreliminaryStreamUserHandlerTest {

  @Autowired
  private ApplicationEventPublisher eventPublisher;

  @Autowired
  private UserService userService;

  @Test
  @DisplayName("PreliminaryVerified 이벤트 발행 시 UserService.createUser 호출 확인")
  void whenPreliminaryVerified_thenCreateUserCalled() {
    // given
    String preliminaryId = "pre1";
    String email = "test@example.com";
    String name = "Tester";
    PreliminaryVerified event = new PreliminaryVerified(preliminaryId, email, name);

    // when
    eventPublisher.publishEvent(event);

    // then
    QueryUser query = new QueryUser(preliminaryId);
    assertDoesNotThrow(() -> {
      User foundUser = this.userService.queryUser(query);
      System.out.printf(foundUser.getEmail());
    });
  }

}
