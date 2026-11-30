package io.auction.user.stream;

import io.auction.preliminary.event.PreliminaryVerified;
import io.auction.user.command.CreateUser;
import io.auction.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class PreliminaryStreamUserHandler {
  //
  private static final Logger logger = LoggerFactory.getLogger(PreliminaryStreamUserHandler.class);
  //
  private final UserService userService;

  public PreliminaryStreamUserHandler(UserService userService) {
    //
    this.userService = userService;
  }

  @EventListener
  public void when(PreliminaryVerified event) {
    //
    CreateUser command = new CreateUser(event.getPreliminaryId(), event.getEmail(), event.getName());
    this.userService.createUser(command);
  }

}
