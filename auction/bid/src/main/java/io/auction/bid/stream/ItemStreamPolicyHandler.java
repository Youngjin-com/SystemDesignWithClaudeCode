package io.auction.bid.stream;

import io.auction.bid.aggregate.Lifecycle;
import io.auction.bid.command.ChangePolicy;
import io.auction.bid.command.CreatePolicy;
import io.auction.bid.service.PolicyService;
import io.auction.item.event.ItemConsigned;
import io.auction.item.event.ItemWithdrew;
import io.auction.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ItemStreamPolicyHandler {
  //
  private static final Logger logger = LoggerFactory.getLogger(ItemStreamPolicyHandler.class);
  //
  private final PolicyService policyService;

  public ItemStreamPolicyHandler(PolicyService policyService) {
      //
      this.policyService = policyService;
  }

  @EventListener
  public void on(ItemConsigned event) {
    //
    logger.info("ItemStreamPolicyHandler.on(ItemConsigned)");
    logger.info(JsonUtil.toJson(event));

    CreatePolicy createPolicy = new CreatePolicy(event.getItemId(),
        Lifecycle.valueOf(event.getLifecycle()),
        event.getMinimumPrice(), event.getIncrement(), event.getBuyNowPrice(),
        event.getPeriod());
    this.policyService.createPolicy(createPolicy);
  }

  @EventListener
  public void on(ItemWithdrew event) {
    //
    logger.info("ItemStreamPolicyHandler.on(ItemWithdrew)");
    logger.info(JsonUtil.toJson(event));

    ChangePolicy changePolicy = new ChangePolicy(event.getItemId(),
        Lifecycle.valueOf(event.getLifecycle()));
    this.policyService.changePolicy(changePolicy);
  }

}
