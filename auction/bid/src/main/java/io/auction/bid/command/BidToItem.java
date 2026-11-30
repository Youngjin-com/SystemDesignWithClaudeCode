package io.auction.bid.command;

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
public class BidToItem extends AbstractedCommand implements Validatable {
    //
    private transient String itemId;
    //
    private int bidPrice;

  @Override
  public void validate() {
    //
    if (StringUtil.isEmpty(itemId)) {
      throw new IllegalArgumentException("itemId cannot be empty");
    }
    if (bidPrice <= 0) {
      throw new IllegalArgumentException("bidPrice cannot be negative");
    }
  }
}
