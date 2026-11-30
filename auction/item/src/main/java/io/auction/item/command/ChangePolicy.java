package io.auction.item.command;

import io.auction.Validatable;
import io.auction.message.AbstractedCommand;
import io.auction.language.Period;
import jodd.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChangePolicy extends AbstractedCommand implements Validatable {
    //
    private transient String itemId;
    // 시작가, 호가단위, 즉시구매가
    private int minimumPrice;
    private int increment;
    private int buyNowPrice;
    // 경매기간
    private Period period;

    @Override
    public void validate() {
        //
        if (StringUtil.isEmpty(itemId)) {
            throw new IllegalArgumentException("The itemId is empty.");
        }
    }
}
