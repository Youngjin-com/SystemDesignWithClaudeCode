package io.auction.bid.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class BiddingPriceException extends RuntimeException {
  //
  private int currentPrice;
}
