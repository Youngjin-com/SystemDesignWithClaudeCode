package io.auction.item.stream;

import io.auction.bid.event.Bidded;
import io.auction.bid.event.Won;
import io.auction.item.command.ChangeCurrentPrice;
import io.auction.item.command.Win;
import io.auction.item.service.ItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class BidStreamItemHandler {
  //
  private static final Logger logger = LoggerFactory.getLogger(BidStreamItemHandler.class);
  //
  private final ItemService itemService;

  public BidStreamItemHandler(ItemService itemService) {
    //
    this.itemService = itemService;
  }

  @EventListener
  public void when(Bidded event) {
    //
    logger.info("BidStreamItemHandler.when(Bidded)");

    ChangeCurrentPrice command = new ChangeCurrentPrice(event.getItemId(), event.getCurrentPrice());
    this.itemService.changeCurrentPrice(command);
  }

  @EventListener
  public void when(Won event) {
    //
    logger.info("BidStreamItemHandler.when(Won)");

    Win command = new Win(event.getItemId(), event.getPrice());
    this.itemService.win(command);
  }

}
