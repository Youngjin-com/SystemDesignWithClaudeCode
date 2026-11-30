package io.auction.item.command;

import io.auction.message.AbstractedCommand;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChangeCurrentPrice extends AbstractedCommand {
    //
    private String itemId;
    //
    private int price;
}
