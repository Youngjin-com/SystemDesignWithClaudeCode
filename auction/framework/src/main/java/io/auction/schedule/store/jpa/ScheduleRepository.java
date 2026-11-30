package io.auction.schedule.store.jpa;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface ScheduleRepository extends JpaRepository<ScheduleJpo, String> {
    //
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ScheduleJpo> queryByScheduleId(String scheduleId);
}
