package io.auction.bid.service;

import io.auction.bid.aggregate.Bid;
import io.auction.bid.aggregate.Policy;
import io.auction.bid.command.BidToItem;
import io.auction.bid.command.BuyNow;
import io.auction.bid.command.CancelBid;
import io.auction.bid.event.Bidded;
import io.auction.bid.event.Won;
import io.auction.bid.exception.CannotBuyNowException;
import io.auction.bid.exception.NotLatestBidException;
import io.auction.bid.query.QueryBidderBids;
import io.auction.bid.query.QueryItemBids;
import io.auction.bid.store.BidStore;
import io.auction.bid.store.PolicyStore;
import io.auction.item.proxy.ItemProxy;
import io.auction.outbox.Outbox;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BidProxyService {
  //
  private final ItemProxy itemProxy;
  //
  private final PolicyStore policyStore;
  private final BidStore bidStore;
  //
  private final Outbox outbox;

  public BidProxyService(ItemProxy itemProxy,
                         BidStore bidStore,
                         PolicyStore policyStore,
                         Outbox outbox) {
      //
      this.itemProxy = itemProxy;
      this.bidStore = bidStore;
      this.policyStore = policyStore;
      this.outbox = outbox;
  }

  public void bidToItem(BidToItem command) {
    // using HTTP API
    Policy policy = this.itemProxy.queryPolicy(command.getItemId());

    policy.biddable(command);

    Bid bid = new Bid(command);
    this.bidStore.create(bid);

    long numberOfBids = this.bidStore.queryNumberOfBids(command.getItemId());

    Bidded event = new Bidded(command.getItemId(), command.getBidPrice(), numberOfBids);
    this.outbox.publish(event);
  }

  public void cancelBid(CancelBid command) {
    //
    Optional<Bid> latestBid = this.bidStore.queryLatestBid(command.getItemId());
    if (latestBid.isEmpty()) {
        throw new NotLatestBidException();
    }
    if (!command.getBidId().equals(latestBid.get().getBidId())) {
        throw new NotLatestBidException();
    }

    Bid bid = this.bidStore.query(command.getBidId());
    bid.cancel(command);
    this.bidStore.update(bid);

    latestBid = this.bidStore.queryLatestBid(command.getItemId());
    long numberOfBids = this.bidStore.queryNumberOfBids(command.getItemId());
    if (latestBid.isEmpty()) {
        this.outbox.publish(new Bidded(command.getItemId(), 0, numberOfBids));
    } else {
        this.outbox.publish(new Bidded(latestBid.get().getItemId(), latestBid.get().getBidPrice(), numberOfBids));
    }
  }

  public void buyNow(BuyNow command) {
    //
    Policy policy = this.policyStore.query(command.getItemId());
    if (!policy.canBuyNow()) {
      throw new CannotBuyNowException(policy.getCurrentPrice(), policy.getBuyNowPrice());
    }

    Bid bid = new Bid(command, policy.getBuyNowPrice());
    this.bidStore.create(bid);

    policy.won();
    this.policyStore.update(policy);

    Won event = new Won(command.getItemId(), policy.getBuyNowPrice());
    this.outbox.publish(event);
  }

  public List<Bid> queryItemBids(QueryItemBids query) {
    //
    return this.bidStore.queryItemBids(query.getItemId());
  }

  public List<Bid> queryBidderBids(QueryBidderBids query) {
    //
    return this.bidStore.queryBidderBids(query.getBidderId());
  }

}
