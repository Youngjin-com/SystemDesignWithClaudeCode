package io.auction.schedule.schedule;

import io.auction.schedule.aggregate.Schedule;
import io.auction.schedule.event.ScheduleRipened;
import io.auction.schedule.store.ScheduleStore;
import io.auction.util.HostUtil;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@Transactional
public class Scheduler {
    //
    private final ScheduleStore scheduleStore;
    private final ApplicationEventPublisher applicationEventPublisher;

    public Scheduler(ScheduleStore scheduleStore,
                     ApplicationEventPublisher applicationEventPublisher) {
        this.scheduleStore = scheduleStore;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @EventListener
    @Transactional
    public void on(ScheduleRipened event) {
        //
        String schedulerName = HostUtil.getHostName();

        Optional<Schedule> schedule = this.scheduleStore.query(event.getScheduleId());
        if (schedule.isPresent()) {
            schedule.get().assignScheduler(schedulerName);
            this.scheduleStore.update(schedule.get());
            this.applicationEventPublisher.publishEvent(schedule.get());
            scheduleStore.delete(schedule.get().getScheduleId());
        }
    }
}
