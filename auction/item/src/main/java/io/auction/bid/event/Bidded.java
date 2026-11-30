package io.auction.bid.event;

import io.auction.message.AbstractedEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Bidded extends AbstractedEvent {
    //
    private String itemId;
    //
    private int currentPrice;

    @Override
    public String identifier() {
        //
        return this.itemId;
    }
}
