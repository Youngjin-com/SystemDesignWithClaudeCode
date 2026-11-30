package io.auction.bid.store;

import io.auction.bid.aggregate.Bid;
import io.auction.bid.aggregate.State;
import io.auction.bid.store.jpa.BidJpo;
import io.auction.bid.store.jpa.BidRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Repository
public class BidStore {
    //
    private final BidRepository bidRepository;

    public BidStore(BidRepository bidRepository) {
        //
        this.bidRepository = bidRepository;
    }

    public void create(Bid bid) {
        //
        this.bidRepository.save(new BidJpo(bid));
    }

    public void update(Bid bid) {
        //
        this.bidRepository.save(new BidJpo(bid));
    }

    public Optional<Bid> queryLatestBid(String itemId) {
        //
        Optional<BidJpo> jpo = this.bidRepository.queryTopByItemIdAndStateOrderByBidTimeDesc(itemId, State.Active.toString());
        return jpo.map(BidJpo::toBid);
    }

    public List<Bid> queryItemBids(String itemId) {
        //
        List<BidJpo> jpos = this.bidRepository.queryByItemId(itemId);
        return jpos.stream().map(BidJpo::toBid).toList();
    }

    public Bid query(String bidId) {
        //
        Optional<BidJpo> jpo = this.bidRepository.queryByBidId(bidId);
        if (jpo.isPresent()) {
            return jpo.get().toBid();
        }
        throw new NoSuchElementException(String.format("Bid(%s) is not found.", bidId));
    }

    public List<Bid> queryBidderBids(String bidderId) {
        //
        List<BidJpo> jpos = this.bidRepository.queryByBidderIdOrderByBidTimeDesc(bidderId);
        return jpos.stream().map(BidJpo::toBid).toList();
    }

    public long queryNumberOfBids(String itemId) {
        //
        return this.bidRepository.countByItemIdAndState(itemId, State.Active.toString());
    }
}
