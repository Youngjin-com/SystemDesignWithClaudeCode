package io.auction.paging;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class Pagination<T> {
    //
    private int page;
    private int pageSize;
    //
    private List<T> elements;
    //
    private long totalPages;
    private long totalElements;
}
