package ai.auction.bid.event;

import ai.auction.language.AbstractedEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Bided extends AbstractedEvent {
    //
    private String lotId;
    private int bidPrice;
}
