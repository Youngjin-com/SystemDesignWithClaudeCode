package io.auction.bid.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class IncrementalPriceException extends RuntimeException {
    //
    private int incrementalPrice;
}
