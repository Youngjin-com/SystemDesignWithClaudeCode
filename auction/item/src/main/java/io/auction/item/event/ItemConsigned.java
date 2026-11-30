package io.auction.item.event;

import io.auction.message.AbstractedEvent;
import io.auction.language.Period;
import io.auction.messaging.Event;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Event(propagate = true)
public class ItemConsigned extends AbstractedEvent {
    // 상품식별자
    private String itemId;
    //
    private String lifecycle;
    // 시작가, 호가단위, 즉시구매가
    private int minimumPrice;
    private int increment;
    private int buyNowPrice;
    // 경매기간
    private Period period;

    @Override
    public String identifier() {
        //
        return this.itemId;
    }
}
