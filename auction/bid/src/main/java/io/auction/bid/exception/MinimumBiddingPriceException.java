package io.auction.bid.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class MinimumBiddingPriceException extends RuntimeException {
  //
  private int minimumPrice;
}
