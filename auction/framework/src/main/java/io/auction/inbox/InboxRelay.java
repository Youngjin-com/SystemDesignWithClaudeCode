package io.auction.inbox;

import io.auction.context.Request;
import io.auction.context.RequestContext;
import io.auction.inbox.jpa.InboxJpo;
import io.auction.language.Identity;
import io.auction.message.AbstractedCommand;
import io.auction.message.AbstractedEvent;
import io.auction.language.IdName;
import io.auction.lock.lock.Lock;
import io.auction.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class InboxRelay {
    //
    private final Logger logger = LoggerFactory.getLogger(InboxRelay.class);
    //
    private final String serviceName;
    //
    private final InboxStore inboxStore;
    private final ApplicationContext applicationContext;
    //
    private final Lock lock;

    public InboxRelay(@Value("${spring.application.name}") String serviceName,
                      InboxStore inboxStore,
                      ApplicationContext applicationContext,
                      Lock lock) {
        //
        this.serviceName = serviceName;
        //
        this.inboxStore = inboxStore;
        this.applicationContext = applicationContext;
        this.lock = lock;
    }

    @Scheduled(fixedDelay = 500L)
    @Transactional
    public void publish() {
        //
        String lockName = "space:" + serviceName + ":locks:inbox";
        boolean lockAcquired = lock.acquireLock(lockName, 1, 10, TimeUnit.SECONDS);
        if (!lockAcquired) {
            return;
        }

        List<InboxJpo> jpos = this.inboxStore.queryRelayingMessages();
        jpos.forEach(jpo -> {
            //
            try {
                Identity identity = JsonUtil.fromJson(jpo.getIdentity(), Identity.class);
                Request request = new Request();
                request.setIdentity(identity);
                RequestContext.request.set(request);

                Class<?> clazz = Class.forName(jpo.getTypeName());

                // publish events
                if (AbstractedEvent.class.isAssignableFrom(clazz)) {
                    AbstractedEvent event = (AbstractedEvent) JsonUtil.fromJson(jpo.getPayload(), clazz);
                    this.applicationContext.publishEvent(event);
                }

                // publish commands
                if (AbstractedCommand.class.isAssignableFrom(clazz)) {
                    AbstractedCommand command = (AbstractedCommand) JsonUtil.fromJson(jpo.getPayload(), clazz);
                    this.applicationContext.publishEvent(command);
                }

                jpo.setRelayed(true);
                this.inboxStore.update(jpo);
            } catch (ClassNotFoundException e) {
                logger.error(String.format("%s type is not found.", jpo.getTypeName()));
            }
        });

        this.lock.releaseLock(lockName);
    }

}
