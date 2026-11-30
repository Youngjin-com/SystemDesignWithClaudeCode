package io.auction.bid.aggregate;

import io.auction.bid.command.BidToItem;
import io.auction.bid.command.ChangeCurrentPrice;
import io.auction.bid.command.ChangePolicy;
import io.auction.bid.exception.*;
import io.auction.bid.command.CreatePolicy;
import io.auction.language.Period;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Policy {
  // 상품식별자
  private String itemId;
  // 라이프사이클
  private Lifecycle lifecycle;
  // 최고입찰가
  private int currentPrice;
  // 시작가, 호가단위, 즉시구매가
  private int minimumPrice;
  private int increment;
  private int buyNowPrice;
  // 경매기간
  private Period period;

  public Policy(CreatePolicy command) {
    //
    this.itemId = command.getItemId();
    //
    this.lifecycle = command.getLifecycle();
    //
    this.currentPrice = 0;
    //
    this.minimumPrice = command.getMinimumPrice();
    this.increment = command.getIncrement();
    this.buyNowPrice = command.getBuyNowPrice();
    //
    this.period = command.getPeriod();
  }

  public boolean canBuyNow() {
    //
    if (this.currentPrice >= this.buyNowPrice) {
      return false;
    }
    return true;
  }

  public void biddable(BidToItem command) {
    // 상태
    if (lifecycle != Lifecycle.Open) {
        throw new NotOpenException();
    }

    // 입찰기간
    if (!period.between()) {
        throw new NotBiddingTimeException();
    }

    // 최소 입찰금액
    if (command.getBidPrice() < this.minimumPrice) {
        throw new MinimumBiddingPriceException(this.minimumPrice);
    }

    // 현재 입찰금액
    if (command.getBidPrice() <= this.currentPrice) {
      throw new BiddingPriceException(this.currentPrice);
    }

    // 호가단위
    if (command.getBidPrice() % increment != 0) {
        throw new IncrementalPriceException(this.increment);
    }
  }

  public void changeCurrentPrice(ChangeCurrentPrice command) {
      //
      this.currentPrice = command.getPrice();
  }

  public void changePolicy(ChangePolicy command) {
    //
    this.lifecycle = command.getLifecycle();
  }

  public void won() {
    //
    this.lifecycle = Lifecycle.Awarded;
  }

}
