package io.auction.schedule.schedule;

import io.auction.schedule.aggregate.Schedule;
import io.auction.schedule.store.ScheduleStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class ScheduleReconstituter {
    //
    private static final Logger logger = LoggerFactory.getLogger(ScheduleReconstituter.class);
    //
    private final TaskScheduler taskScheduler;
    private final ScheduleStore scheduleStore;
    private final ApplicationEventPublisher applicationEventPublisher;

    public ScheduleReconstituter(TaskScheduler taskScheduler,
                                 ScheduleStore scheduleStore,
                                 ApplicationEventPublisher applicationEventPublisher) {
        //
        this.taskScheduler = taskScheduler;
        this.scheduleStore = scheduleStore;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void constitute() {
        //
        logger.info("ScheduleReconstituter.constitute()");

        List<Schedule> schedules = this.scheduleStore.querySchedules();

        schedules.parallelStream().forEach(schedule -> {
            schedule.setApplicationEventPublisher(this.applicationEventPublisher);
            if (schedule.expired()) {
                this.taskScheduler.schedule(schedule, Instant.ofEpochMilli(System.currentTimeMillis() + 100));
            } else {
                this.taskScheduler.schedule(schedule, Instant.ofEpochMilli(schedule.getTime().getTime()));
            }
        });

        logger.info(String.format("reserved schedule(%d) is registered.", schedules.size()));
    }
}
