package io.auction.bid.aggregate;

public enum Lifecycle {
    /**
     * 준비
     */
    Ready,
    /**
     * 입찰중
     */
    Open,
    /**
     * 입찰마감
     */
    Closed,
    /**
     * 낙찰
     */
    Awarded,
    /**
     * 유찰(입찰 없음)
     */
    Failed,
    /**
     * 취소(판매자가 취소)
     */
    Canceled;
}