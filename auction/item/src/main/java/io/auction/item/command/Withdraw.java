package io.auction.item.command;

import io.auction.Validatable;
import io.auction.message.AbstractedCommand;
import io.auction.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Withdraw extends AbstractedCommand implements Validatable {
    //
    private String itemId;

    @Override
    public void validate() {
        //
        if (StringUtil.isEmpty(itemId)) {
            throw new IllegalArgumentException("The itemId is empty.");
        }
    }

}
