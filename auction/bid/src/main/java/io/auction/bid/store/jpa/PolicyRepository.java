package io.auction.bid.store.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PolicyRepository extends JpaRepository<PolicyJpo, String> {
    //
    Optional<PolicyJpo> queryByItemId(String itemId);
}
