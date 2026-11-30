package io.auction.passport.service;

import io.auction.language.Identity;
import io.auction.passport.aggregate.Passport;
import io.auction.passport.command.SignIn;
import io.auction.passport.store.PassportStore;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class AuthenticationServiceTest {

  @Autowired
  private PassportStore passportStore;

  @Autowired
  private AuthenticationService authenticationService;

  @Test
  @DisplayName("올바른 자격 증명으로 로그인 시 Identity 반환")
  void signIn_ValidCredentials_ReturnsIdentity() {
    // given
    String email = "test@example.com";
    String password = "password";
    String passportId = "id1";
    String name = "Tester";
    SignIn command = new SignIn(email, password);

    Passport passport = new Passport();
    passport.setPassportId(passportId);
    passport.setEmail(email);
    passport.setName(name);
    passport.setPassword(password);

    passportStore.create(passport);

    // when
    Identity identity = authenticationService.signIn(command);

    // then
    assertNotNull(identity);
    assertEquals(passportId, identity.id());
    assertEquals(email, identity.email());
    assertEquals(name, identity.name());
  }

  @Test
  @DisplayName("잘못된 비밀번호로 로그인 시 BadCredentialsException 발생")
  void signIn_InvalidPassword_ThrowsBadCredentialsException() {
    // given
    String email = "test@example.com";
    String correctPassword = "password";
    String wrongPassword = "wrong";
    String passportId = "id2";
    SignIn command = new SignIn(email, wrongPassword);

    Passport passport = new Passport();
    passport.setPassportId(passportId);
    passport.setEmail(email);
    passport.setName("Tester");
    passport.setPassword(correctPassword);

    passportStore.create(passport);

    // when & then
    assertThrows(BadCredentialsException.class, () -> authenticationService.signIn(command));
  }

}
