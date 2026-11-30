package io.auction.bid.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class CannotBuyNowException extends RuntimeException {
  //
  private int currentPrice;
  private int buyNowPrice;
}
