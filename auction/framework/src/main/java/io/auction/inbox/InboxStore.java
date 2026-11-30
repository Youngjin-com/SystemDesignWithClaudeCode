package io.auction.inbox;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import io.auction.inbox.jpa.InboxJpo;
import io.auction.inbox.jpa.InboxRepository;
import io.auction.inbox.jpa.QInboxJpo;
import io.auction.message.AbstractedCommand;
import io.auction.message.AbstractedEvent;
import io.auction.util.JsonUtil;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class InboxStore {
    //
    private static final Logger logger = LoggerFactory.getLogger(InboxStore.class);
    //
    private final InboxRepository inboxRepository;
    //
    private final JPAQueryFactory queryFactory;

    public InboxStore(InboxRepository inboxRepository,
                      EntityManager entityManager) {
        //
        this.inboxRepository = inboxRepository;
        this.queryFactory = new JPAQueryFactory(entityManager);
    }

    public void create(AbstractedCommand command) {
        //
        InboxJpo jpo = new InboxJpo();
        jpo.setMessageId(command.messageId());
        jpo.setTypeName(command.getClass().getName());
        jpo.setPayload(JsonUtil.toJson(command));
        jpo.setTime(command.time());
        jpo.setIdentity(JsonUtil.toJson(command.identity()));
        jpo.setRelayed(false);
        jpo.setSkipped(false);
        jpo.setRevision(0);

        this.inboxRepository.save(jpo);
    }

    public void create(AbstractedEvent event) {
        //
        InboxJpo jpo = new InboxJpo();
        jpo.setMessageId(event.messageId());
        jpo.setTypeName(event.getClass().getName());
        jpo.setPayload(JsonUtil.toJson(event));
        jpo.setTime(event.getTime());
        jpo.setIdentity(JsonUtil.toJson(event.identity()));
        jpo.setRelayed(false);
        jpo.setSkipped(false);
        jpo.setRevision(0);

        this.inboxRepository.save(jpo);
    }

    public void update(InboxJpo jpo) {
        //
        this.inboxRepository.save(jpo);
    }

    public List<InboxJpo> queryRelayingMessages() {
        //
        QInboxJpo inboxJpo = QInboxJpo.inboxJpo;

        JPAQuery<InboxJpo> jpaQuery = queryFactory.select(inboxJpo).from(inboxJpo);
        jpaQuery.where(inboxJpo.relayed.eq(false));
        jpaQuery.where(inboxJpo.skipped.eq(false));
        jpaQuery.orderBy(inboxJpo.time.asc());
        jpaQuery.limit(5L);

        // FIXME
        //jpaQuery.setLockMode(LockModeType.PESSIMISTIC_READ);
        //jpaQuery.setHint("jakarta.persistence.lock.timeout", "3000");

        List<InboxJpo> jpos = jpaQuery.fetch();

        return jpos.stream().toList();
    }

}
