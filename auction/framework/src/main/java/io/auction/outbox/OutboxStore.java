package io.auction.outbox;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import io.auction.outbox.jpa.OutboxJpo;
import io.auction.outbox.jpa.OutboxRepository;
import io.auction.outbox.jpa.QOutboxJpo;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OutboxStore {
    //
    private static final Logger logger = LoggerFactory.getLogger(OutboxStore.class);
    //
    private final OutboxRepository outboxRepository;
    //
    private final JPAQueryFactory queryFactory;

    public OutboxStore(OutboxRepository outboxRepository,
                       EntityManager entityManager) {
        //
        this.outboxRepository = outboxRepository;
        this.queryFactory = new JPAQueryFactory(entityManager);
    }

    public void update(OutboxJpo jpo) {
        //
        this.outboxRepository.save(jpo);
    }

    public List<OutboxJpo> queryRelayingMessages() {
        //
        QOutboxJpo outboxJpo = QOutboxJpo.outboxJpo;

        JPAQuery<OutboxJpo> jpaQuery = queryFactory.select(outboxJpo).from(outboxJpo);
        jpaQuery.where(outboxJpo.relayed.eq(false));
        jpaQuery.where(outboxJpo.skipped.eq(false));
        jpaQuery.orderBy(outboxJpo.time.asc());
        jpaQuery.limit(5L);

        // FIXME
        //jpaQuery.setLockMode(LockModeType.PESSIMISTIC_READ);
        //jpaQuery.setHint("jakarta.persistence.lock.timeout", "3000");

        List<OutboxJpo> jpos = jpaQuery.fetch();

        return jpos.stream().toList();
    }
}
