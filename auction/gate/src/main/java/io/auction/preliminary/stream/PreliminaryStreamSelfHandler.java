package io.auction.preliminary.stream;

import io.auction.preliminary.command.ExpireSecret;
import io.auction.preliminary.event.PreliminaryCreated;
import io.auction.preliminary.event.SecretExpired;
import io.auction.preliminary.service.PreliminaryService;
import io.auction.schedule.aggregate.Schedule;
import io.auction.schedule.service.ScheduleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class PreliminaryStreamSelfHandler {
    //
    private static final Logger logger = LoggerFactory.getLogger(PreliminaryStreamSelfHandler.class);
    //
    private final ScheduleService scheduleService;
    private final PreliminaryService preliminaryService;

    public PreliminaryStreamSelfHandler(ScheduleService scheduleService,
                                        PreliminaryService preliminaryService) {
        //
        this.scheduleService = scheduleService;
        this.preliminaryService = preliminaryService;
    }

    /**
     * 예비사용자를 등록하면 인증코드 만료을 위한 스케줄을 생성한다.
     * @param event
     */
    @EventListener
    public void on(PreliminaryCreated event) {
        //
        logger.info("PreliminaryStreamHandler.on(PreliminaryCreated)");

        Schedule schedule = new Schedule(new SecretExpired(event.getPreliminaryId()), new Date(event.getExpireTime()), event.getPreliminaryId());
        this.scheduleService.schedule(schedule);
    }

    /**
     * 인증코드 만료시간이 되면 인증코드 상태를 변경한다.
     * @param event
     */
    @EventListener
    public void on(SecretExpired event) {
        //
        logger.info("PreliminaryStreamHandler.on(SecretExpired)");

        ExpireSecret command = new ExpireSecret(event.getPreliminaryId());
        this.preliminaryService.expireSecret(command);
    }
}
