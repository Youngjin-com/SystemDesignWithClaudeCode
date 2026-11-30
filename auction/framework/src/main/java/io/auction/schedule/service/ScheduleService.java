package io.auction.schedule.service;

import io.auction.schedule.aggregate.Schedule;
import io.auction.schedule.store.ScheduleStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;

@Component
public class ScheduleService {
    //
    private static final Logger logger = LoggerFactory.getLogger(ScheduleService.class);
    //
    private final TaskScheduler taskScheduler;
    private final ScheduleStore scheduleStore;
    private final ApplicationEventPublisher applicationEventPublisher;

    public ScheduleService(TaskScheduler taskScheduler,
                           ScheduleStore scheduleStore,
                           ApplicationEventPublisher applicationEventPublisher) {
        //
        this.taskScheduler = taskScheduler;
        this.scheduleStore = scheduleStore;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public void schedule(Schedule schedule) {
        //
        schedule.setApplicationEventPublisher(this.applicationEventPublisher);
        this.scheduleStore.create(schedule);
        this.taskScheduler.schedule(schedule, schedule.getTime().toInstant());
    }

}
