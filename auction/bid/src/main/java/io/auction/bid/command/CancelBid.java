package io.auction.bid.command;

import io.auction.message.AbstractedCommand;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CancelBid extends AbstractedCommand {
    //
    private String itemId;
    //
    private String bidId;
}
