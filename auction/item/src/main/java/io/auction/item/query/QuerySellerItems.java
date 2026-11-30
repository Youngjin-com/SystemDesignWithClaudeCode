package io.auction.item.query;

import io.auction.Validatable;
import io.auction.message.AbstractedQuery;
import io.auction.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QuerySellerItems extends AbstractedQuery implements Validatable {
  //
  private String sellerId;
  //
  private int page;
  private int pageSize;

  @Override
  public void validate() {
    //
    if (StringUtil.isEmpty(sellerId)) {
      throw new IllegalArgumentException("The sellerId is empty.");
    }
  }

}
