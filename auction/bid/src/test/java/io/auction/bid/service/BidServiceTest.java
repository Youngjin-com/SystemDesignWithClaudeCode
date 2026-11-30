package io.auction.bid.service;

import io.auction.bid.aggregate.Bid;
import io.auction.bid.aggregate.Lifecycle;
import io.auction.bid.command.BidToItem;
import io.auction.bid.command.BuyNow;
import io.auction.bid.command.CancelBid;
import io.auction.bid.command.CreatePolicy;
import io.auction.bid.exception.NotLatestBidException;
import io.auction.bid.query.QueryBidderBids;
import io.auction.bid.query.QueryItemBids;
import io.auction.language.Identity;
import io.auction.language.Period;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class BidServiceTest {
    //
    @Autowired
    private BidService bidService;
    @Autowired
    private PolicyService policyService;

    @BeforeEach
    void setUp() {
        //
        CreatePolicy command = new CreatePolicy("item1", Lifecycle.Open,
            1000, 1000, 10000,
            new Period(System.currentTimeMillis() - 10000, System.currentTimeMillis() + 10000));
        policyService.createPolicy(command);
    }

    @Test
    @DisplayName("bidToItem: 정상적인 입찰 처리 확인")
    void bidToItem_Success() {
        // given
        String itemId = "item1";
        int bidPrice = 5000;
        BidToItem command = new BidToItem(itemId, bidPrice);
        command.identity(new Identity("bidder1", "bidder@test.com", "Bidder 1"));

        // when
        bidService.bidToItem(command);

        // then
        List<Bid> bids = bidService.queryItemBids(new QueryItemBids(itemId));
        assertFalse(bids.isEmpty());
        assertEquals(bidPrice, bids.get(0).getBidPrice());
    }

    @Test
    @DisplayName("cancelBid: 입찰 취소 성공 확인")
    void cancelBid_Success() {
        // given
        String itemId = "item1";
        BidToItem bidCommand = new BidToItem(itemId, 5000);
        bidCommand.identity(new Identity("bidder1", "bidder@test.com", "Bidder 1"));
        bidService.bidToItem(bidCommand);

        List<Bid> bids = bidService.queryItemBids(new QueryItemBids(itemId));
        String bidId = bids.get(0).getBidId();

        CancelBid cancelCommand = new CancelBid(itemId, bidId);
        cancelCommand.identity(new Identity("bidder1", "bidder@test.com", "Bidder 1"));

        // when
        bidService.cancelBid(cancelCommand);

        // then
        List<Bid> updatedBids = bidService.queryItemBids(new QueryItemBids(itemId));
        assertEquals(io.auction.bid.aggregate.State.Inactive, updatedBids.get(0).getState());
    }

    @Test
    @DisplayName("cancelBid: 최신 입찰이 아닌 경우 예외 발생")
    void cancelBid_NotLatest_ThrowsException() {
        // given
        String itemId = "item1";
        // 첫 번째 입찰
        BidToItem bid1 = new BidToItem(itemId, 2000);
        bid1.identity(new Identity("bidder1", "bidder@test.com", "Bidder 1"));
        bidService.bidToItem(bid1);

        List<Bid> bids1 = bidService.queryItemBids(new QueryItemBids(itemId));
        String firstBidId = bids1.get(0).getBidId();

        // 두 번째 입찰 (이게 최신)
        BidToItem bid2 = new BidToItem(itemId, 3000);
        bid2.identity(new Identity("bidder2", "bidder2@test.com", "Bidder 2"));
        bidService.bidToItem(bid2);

        // 첫 번째 입찰을 취소하려고 시도
        CancelBid cancelCommand = new CancelBid(itemId, firstBidId);
        cancelCommand.identity(new Identity("bidder1", "bidder@test.com", "Bidder 1"));

        // when and then
        assertThrows(NotLatestBidException.class, () -> bidService.cancelBid(cancelCommand));
    }

    @Test
    @DisplayName("buyNow: 즉시 구매 성공 확인")
    void buyNow_Success() {
        // given
        String itemId = "item1";
        BuyNow command = new BuyNow(itemId);
        command.identity(new Identity("bidder2", "bidder2@test.com", "Bidder 2"));

        // when
        bidService.buyNow(command);

        // then
        List<Bid> bids = bidService.queryItemBids(new QueryItemBids(itemId));
        assertFalse(bids.isEmpty());
        // Setup에서 buyNowPrice는 10000으로 설정됨
        assertEquals(10000, bids.get(0).getBidPrice());
    }

    @Test
    @DisplayName("queryBidderBids: 입찰자별 입찰 내역 조회 확인")
    void queryBidderBids_Success() {
        // given
        String itemId = "item1";
        String bidderId = "bidder3";
        BidToItem command = new BidToItem(itemId, 4000);
        command.identity(new Identity(bidderId, "bidder3@test.com", "Bidder 3"));
        bidService.bidToItem(command);

        // when
        List<Bid> bidderBids = bidService.queryBidderBids(new QueryBidderBids(bidderId));

        // then
        assertFalse(bidderBids.isEmpty());
        assertEquals(bidderId, bidderBids.get(0).getBidder().id());
    }
}
