package io.auction.schedule.endpoint;

import io.auction.schedule.aggregate.Schedule;
import io.auction.schedule.service.ScheduleService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.UUID;

@RestController
public class ScheduleEndpoint {
    //
    private final ScheduleService scheduleService;

    public ScheduleEndpoint(ScheduleService scheduleService) {
        //
        this.scheduleService = scheduleService;
    }

    @PostMapping(value = "/schedule")
    public void schedule(@RequestParam String id) {
        //
        Schedule schedule = new Schedule(id, new Date(System.currentTimeMillis() + 10000), UUID.randomUUID().toString());
        this.scheduleService.schedule(schedule);
    }
}
