package io.auction.bid.command;

import io.auction.bid.aggregate.Lifecycle;
import io.auction.message.AbstractedCommand;
import io.auction.language.Period;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreatePolicy extends AbstractedCommand {
    //
    private String itemId;
    //
    private Lifecycle lifecycle;
    // 시작가, 호가단위, 즉시구매가
    private int minimumPrice;
    private int increment;
    private int buyNowPrice;
    // 경매기간
    private Period period;
}
