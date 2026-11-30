package io.auction.schedule.event;

import io.auction.schedule.aggregate.Schedule;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleRipened {
    //
    private String scheduleId;
    private String typeName;
    private String identifier;
    private String payload;

    public ScheduleRipened(Schedule schedule) {
        //
        this.scheduleId = schedule.getScheduleId();
        this.typeName = schedule.getTypeName();
        this.identifier = schedule.getIdentifier();
        this.payload = schedule.getPayload();
    }
}
