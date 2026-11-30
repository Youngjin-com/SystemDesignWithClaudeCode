package io.auction.bid.store.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BidRepository extends JpaRepository<BidJpo, String> {
    //
    Optional<BidJpo> queryByBidId(String bidId);
    List<BidJpo> queryByItemId(String itemId);
    List<BidJpo> queryByBidderIdOrderByBidTimeDesc(String bidderId);
    Optional<BidJpo> queryTopByItemIdAndStateOrderByBidTimeDesc(String itemId, String state);
    long countByItemIdAndState(String itemId, String state);
}
