package io.auction.item.store.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ItemRepository extends JpaRepository<ItemJpo, String> {
    //
    Optional<ItemJpo> queryByItemId(String itemId);
}
