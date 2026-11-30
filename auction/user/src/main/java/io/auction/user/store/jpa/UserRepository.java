package io.auction.user.store.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserJpo, String> {
  //
  void deleteByUserId(String userId);
  Optional<UserJpo> queryByUserId(String userId);
}
