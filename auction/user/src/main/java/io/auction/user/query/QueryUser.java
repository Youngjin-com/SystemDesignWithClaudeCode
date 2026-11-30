package io.auction.user.query;

import io.auction.message.AbstractedQuery;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QueryUser extends AbstractedQuery {
  //
  private String userId;
}
