package io.auction.preliminary.query;

import io.auction.preliminary.aggregate.SecretState;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QueryPreliminaries {
    //
    private int page;
    private int pageSize;
    //
    private SecretState state;
}
