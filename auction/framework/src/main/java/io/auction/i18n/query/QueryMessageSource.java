package io.auction.i18n.query;

import io.auction.message.AbstractedQuery;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QueryMessageSource extends AbstractedQuery {
    //
    private String messageId;
    private String locale;
}
