package io.auction.bid.command;

import io.auction.bid.aggregate.Lifecycle;
import io.auction.language.Period;
import io.auction.message.AbstractedCommand;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChangePolicy extends AbstractedCommand {
    //
    private String itemId;
    //
    private Lifecycle lifecycle;

}
