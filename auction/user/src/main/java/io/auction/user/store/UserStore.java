package io.auction.user.store;

import io.auction.user.aggregate.User;
import io.auction.user.service.UserService;
import io.auction.user.store.jpa.UserJpo;
import io.auction.user.store.jpa.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.NoSuchElementException;
import java.util.Optional;

@Repository
public class UserStore {
  //
  private static final Logger logger = LoggerFactory.getLogger(UserStore.class);
  //
  private final UserRepository userRepository;

  public UserStore(UserRepository userRepository) {
    //
    this.userRepository = userRepository;
  }

  public void createUser(User user) {
    //
    this.userRepository.save(new UserJpo(user));
  }

  public void delete(String userId) {
    //
    this.userRepository.deleteByUserId(userId);
  }

  public User queryUser(String userId) {
    //
    Optional<UserJpo> jpo = this.userRepository.queryByUserId(userId);
    if (jpo.isEmpty()) {
      throw new NoSuchElementException(String.format("User(%s) is not found", userId));
    }
    return jpo.get().toUser();
  }
}
