package io.auction.bid.stream;

import io.auction.bid.command.ChangeCurrentPrice;
import io.auction.bid.event.Bidded;
import io.auction.bid.service.PolicyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class BidStreamPolicyHandler {
    //
    private static final Logger logger = LoggerFactory.getLogger(BidStreamPolicyHandler.class);
    //
    private final PolicyService policyService;

    public BidStreamPolicyHandler(PolicyService policyService) {
        //
        this.policyService = policyService;
    }

    @EventListener
    public void on(Bidded event) {
        //
        logger.info("BidStreamPolicyHandler.on(Bidded)");

        ChangeCurrentPrice command = new ChangeCurrentPrice(event.getItemId(), event.getCurrentPrice());
        this.policyService.changeCurrentPrice(command);
    }
}
