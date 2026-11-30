package io.auction.bid.aggregate;

import io.auction.bid.command.BidToItem;
import io.auction.bid.command.BuyNow;
import io.auction.bid.command.CancelBid;
import io.auction.language.IdName;
import io.auction.language.Identity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Bid {
  //
  private String bidId;
  // 상품식별자, 입찰가격, 입찰시각
  private String itemId;
  private int bidPrice;
  private LocalDateTime bidTime;
  // 상태(활성/비활성)
  private State state;
  // 입찰자
  private IdName bidder;

  public Bid(BidToItem command) {
    //
    this.bidId = UUID.randomUUID().toString();
    //
    this.itemId = command.getItemId();
    this.bidPrice = command.getBidPrice();
    this.bidTime = LocalDateTime.now();
    //
    this.state = State.Active;
    //
    this.bidder = command.identity().toIdName();
  }

  public Bid(BuyNow command, int buyNowPrice) {
    //
    this.bidId = UUID.randomUUID().toString();
    //
    this.itemId = command.getItemId();
    this.bidPrice = buyNowPrice;
    this.bidTime = LocalDateTime.now();
    //
    this.state = State.Active;
    //
    this.bidder = command.identity().toIdName();
  }

  public void cancel(CancelBid command) {
    //
    this.state = State.Inactive;
  }

}
