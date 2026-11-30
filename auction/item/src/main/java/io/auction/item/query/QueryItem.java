package io.auction.item.query;

import io.auction.message.AbstractedQuery;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QueryItem extends AbstractedQuery {
    //
    private String itemId;
}
