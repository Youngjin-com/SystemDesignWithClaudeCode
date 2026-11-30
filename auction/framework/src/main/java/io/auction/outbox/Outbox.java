package io.auction.outbox;

import io.auction.message.AbstractedEvent;
import io.auction.messaging.Event;
import io.auction.outbox.jpa.OutboxJpo;
import io.auction.outbox.jpa.OutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class Outbox {
    //
    private static final Logger logger = LoggerFactory.getLogger(Outbox.class);
    //
    private final OutboxRepository outboxRepository;
    //
    private final ApplicationEventPublisher eventPublisher;

    public Outbox(OutboxRepository outboxRepository,
                  ApplicationEventPublisher eventPublisher) {
        //
        this.outboxRepository = outboxRepository;
        this.eventPublisher = eventPublisher;
    }

    /**
     * 스프링 컨택스트에서 이벤트를 발행하고 이벤트를 데이터베이스에 저장한다.
     * 데이터베이스에 저장한 이벤트는 선택적(외부 발행 이벤트인 경우)으로 브로커에 발행한다.
     * @param event
     */
    public void publish(AbstractedEvent event) {
        //
        this.eventPublisher.publishEvent(event);
        logger.info("Published event {}", event);

        Event annotation = event.getClass().getAnnotation(Event.class);
        if (annotation != null && annotation.propagate()) {
            OutboxJpo jpo = new OutboxJpo(event);
            this.outboxRepository.save(jpo);
        }
    }
}
