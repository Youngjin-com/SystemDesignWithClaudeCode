package io.auction.schedule.stream;

import io.auction.lock.lock.Lock;
import io.auction.lock.lock.RedisLock;
import io.auction.schedule.event.ScheduleRipened;
import io.auction.schedule.store.ScheduleStore;
import io.auction.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class ScheduleHandler {
    //
    private static final Logger logger = LoggerFactory.getLogger(ScheduleHandler.class);
    //
    private final String serviceName;
    //
    private final ScheduleStore scheduleStore;
    private final ApplicationEventPublisher applicationEventPublisher;
    //
    private final Lock lock;

    public ScheduleHandler(@Value("${spring.application.name}") String serviceName,
                           ScheduleStore scheduleStore,
                           ApplicationEventPublisher applicationEventPublisher,
                           RedisLock lock) {
        this.serviceName = serviceName;
        //
        this.scheduleStore = scheduleStore;
        this.applicationEventPublisher = applicationEventPublisher;
        //
        this.lock = lock;
    }

    @EventListener
    public void on(ScheduleRipened event) {
        //
        logger.info("ScheduleHandler.on(ScheduleRipened)");

        String lockName = String.format("space:%s:locks:%s:%s", this.serviceName, event.getTypeName(), event.getIdentifier());
        boolean acquired = this.lock.acquireLock(lockName, 1, 10, TimeUnit.SECONDS);

        if (acquired) {
            try {
                Class clazz = Class.forName(event.getTypeName());
                Object message = JsonUtil.fromJson(event.getPayload(), clazz);
                this.applicationEventPublisher.publishEvent(message);
                logger.info(String.format("%s(%s) is started.", event.getTypeName(), event.getScheduleId()));
                this.scheduleStore.delete(event.getScheduleId());
                this.lock.releaseLock(lockName);
                logger.info(String.format("%s(%s) is completed.", event.getTypeName(), event.getScheduleId()));
            } catch (ClassNotFoundException e) {
                logger.error(String.format("%s is not found.", event.getTypeName()));
            }
        }
    }
}
