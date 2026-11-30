package io.auction.bid.event;

import io.auction.message.AbstractedEvent;
import io.auction.messaging.Event;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Event(propagate = true, partitionSize = 3)
public class Bidded extends AbstractedEvent {
    //
    private String itemId;
    //
    private int currentPrice;
    //
    private long numberOfBids;

    @Override
    public String identifier() {
        //
        return this.itemId;
    }

}
