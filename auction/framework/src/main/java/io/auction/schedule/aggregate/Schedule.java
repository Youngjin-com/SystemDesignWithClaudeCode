package io.auction.schedule.aggregate;

import io.auction.schedule.event.ScheduleRipened;
import io.auction.util.JsonUtil;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Date;
import java.util.UUID;

@Getter
public class Schedule implements Runnable {
    //
    private static final Logger logger = LoggerFactory.getLogger(Schedule.class);
    //
    private String scheduleId;
    private String typeName;
    private String identifier;
    private String payload;
    private Date time;
    private String scheduler;
    //
    @Setter
    private ApplicationEventPublisher applicationEventPublisher;

    public Schedule(Object message, Date time, String identifier) {
        //
        this.scheduleId = UUID.randomUUID().toString();
        this.typeName = message.getClass().getName();
        this.identifier = identifier;
        this.payload = JsonUtil.toJson(message);
        this.time = time;
        this.scheduler = "";
    }

    public Schedule(String scheduleId, String typeName, String identifier, String payload, Date time) {
        //
        this.scheduleId = scheduleId;
        this.typeName = typeName;
        this.identifier = identifier;
        this.payload = payload;
        this.time = time;
        this.scheduler = "";
    }

    public Schedule(String scheduleId, String typeName, String identifier, String payload, Date time, String scheduler) {
        //
        this.scheduleId = scheduleId;
        this.typeName = typeName;
        this.identifier = identifier;
        this.payload = payload;
        this.time = time;
        this.scheduler = scheduler;
    }

    @Override
    public void run() {
        //
        ScheduleRipened event = new ScheduleRipened(this.scheduleId, this.typeName, this.identifier, this.payload);
        this.applicationEventPublisher.publishEvent(event);
    }

    public void assignScheduler(String scheduler) {
        //
        this.scheduler = scheduler;
    }

    public boolean expired() {
        //
        return System.currentTimeMillis() > this.time.getTime();
    }
}
