package io.auction.bid.query;

import io.auction.message.AbstractedQuery;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QueryBidderBids extends AbstractedQuery {
    //
    private String bidderId;
}
