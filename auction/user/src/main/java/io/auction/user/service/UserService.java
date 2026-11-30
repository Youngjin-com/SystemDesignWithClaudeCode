package io.auction.user.service;

import io.auction.outbox.Outbox;
import io.auction.user.aggregate.User;
import io.auction.user.command.CreateUser;
import io.auction.user.command.Leave;
import io.auction.user.event.UserLeaved;
import io.auction.user.query.QueryUser;
import io.auction.user.store.UserStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class UserService {
  //
  private static final Logger logger = LoggerFactory.getLogger(UserService.class);
  //
  private final UserStore userStore;
  //
  private final Outbox outbox;

  public UserService(UserStore userStore,
                     Outbox outbox) {
    //
    this.userStore = userStore;
    this.outbox = outbox;
  }

  public void createUser(CreateUser command) {
    //
    User user = new User(command);
    this.userStore.createUser(user);
  }

  public void leave(Leave command) {
    //
    this.userStore.delete(command.getUserId());

    UserLeaved event = new UserLeaved(command.getUserId());
    this.outbox.publish(event);
  }

  public User queryUser(QueryUser query) {
    //
    return this.userStore.queryUser(query.getUserId());
  }
}
