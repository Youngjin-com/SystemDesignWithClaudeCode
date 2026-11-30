package io.auction.schedule.store;

import io.auction.schedule.aggregate.Schedule;
import io.auction.schedule.store.jpa.ScheduleJpo;
import io.auction.schedule.store.jpa.ScheduleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class ScheduleStore {
    //
    private static final Logger logger = LoggerFactory.getLogger(ScheduleStore.class);
    //
    private final ScheduleRepository scheduleRepository;

    public ScheduleStore(ScheduleRepository scheduleRepository) {
        //
        this.scheduleRepository = scheduleRepository;
    }

    public void create(Schedule schedule) {
        //
        this.scheduleRepository.save(new ScheduleJpo(schedule));
    }

    public Optional<Schedule> query(String scheduleId) {
        //
        Optional<ScheduleJpo> jpo = this.scheduleRepository.queryByScheduleId(scheduleId);
        return jpo.map(ScheduleJpo::toSchedule);
    }

    public List<Schedule> querySchedules() {
        //
        return this.scheduleRepository.findAll().stream()
                .map(ScheduleJpo::toSchedule)
                .collect(Collectors.toList());
    }

    public void update(Schedule schedule) {
        //
        this.scheduleRepository.save(new ScheduleJpo(schedule));
    }

    public void delete(String id) {
        //
        this.scheduleRepository.deleteById(id);
    }
}
