package io.auction.bid.stream;

import io.auction.bid.aggregate.Lifecycle;
import io.auction.bid.store.PolicyStore;
import io.auction.item.event.ItemConsigned;
import io.auction.language.Period;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
@Transactional
public class ItemStreamPolicyHandlerTest {
    //
    @Autowired
    private PolicyStore policyStore;
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Test
    @DisplayName("itemConsigned: 정상적인 입찰 의뢰 동기화")
    void itemConsigned_Success() {
        //

        ItemConsigned event = new ItemConsigned("item2", Lifecycle.Open.toString(),
            1000, 1000, 10000,
            new Period(System.currentTimeMillis() - 10000, System.currentTimeMillis() + 10000));
        this.eventPublisher.publishEvent(event);

        assertDoesNotThrow(() -> {
            policyStore.query("item2");
        });
    }
}
