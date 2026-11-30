package io.auction.bid.endpoint;

import io.auction.bid.aggregate.Lifecycle;
import io.auction.bid.command.BidToItem;
import io.auction.bid.command.CreatePolicy;
import io.auction.bid.service.BidService;
import io.auction.bid.service.PolicyService;
import io.auction.language.Identity;
import io.auction.language.Period;
import io.auction.util.JsonUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class BidEndpointTest {
    //
    @Autowired
    private MockMvc mockMvc;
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
            new Period(System.currentTimeMillis() - 10000, System.currentTimeMillis() + 30000));
        policyService.createPolicy(command);
    }

    @Test
    public void testBidToItem() throws Exception {
        // given
        String itemId = "item1";
        int bidPrice = 5000;
        BidToItem command = new BidToItem(itemId, bidPrice);
        command.identity(new Identity("bidder1", "bidder@test.com", "Bidder 1"));

        // when & then
        mockMvc.perform(post("/{itemId}/bids", itemId)
                .header("command", "BidToItem")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JsonUtil.toJson(command)))
            .andExpect(status().isOk());
    }
}
