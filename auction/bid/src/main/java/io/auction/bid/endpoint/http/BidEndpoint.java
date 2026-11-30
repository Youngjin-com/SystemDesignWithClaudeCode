package io.auction.bid.endpoint.http;

import io.auction.bid.aggregate.Bid;
import io.auction.bid.command.BidToItem;
import io.auction.bid.command.CancelBid;
import io.auction.bid.query.QueryItemBids;
import io.auction.bid.service.BidService;
import io.auction.security.EndpointAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController(value = "bidHttpEndpoint")
public class BidEndpoint {
  //
  private final BidService bidService;

  public BidEndpoint(BidService bidService) {
    //
    this.bidService = bidService;
  }

  @EndpointAuthorize
  @PostMapping(value = "/{itemId}/bids", headers = { "command=BidToItem" })
  public void bidToItem(@PathVariable String itemId,
                        @RequestBody BidToItem command) {
    //
    command.setItemId(itemId);
    command.validate();
    this.bidService.bidToItem(command);
  }

  @EndpointAuthorize(anonymous = true)
  @GetMapping(value = "/{itemId}/bids", headers = { "query=QueryItemBids" })
  public List<Bid> queryItemBids(@PathVariable String itemId) {
    //
    QueryItemBids query = new QueryItemBids(itemId);
    return this.bidService.queryItemBids(query);
  }

  @EndpointAuthorize(anonymous = true)
  @PatchMapping(value = "/{itemId}/bids/{bidId}", headers = { "command=CancelBid" })
  public void cancelBid(@PathVariable String itemId,
                        @PathVariable String bidId) {
    //
    CancelBid command = new CancelBid(itemId, bidId);
    this.bidService.cancelBid(command);
  }

}
