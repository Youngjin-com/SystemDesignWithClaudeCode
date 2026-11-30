package io.auction.item.aggregate;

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
     * 거부(낙찰 후 거래거부)
     */
    Refused;
}