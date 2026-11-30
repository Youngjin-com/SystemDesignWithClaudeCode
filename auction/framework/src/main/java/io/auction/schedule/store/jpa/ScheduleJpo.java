package io.auction.schedule.store.jpa;

import io.auction.schedule.aggregate.Schedule;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name = "TB_SCHEDULE",
        indexes = {
                @Index(name = "IX_TYPENAME", columnList = "typeName", unique = false),
                @Index(name = "IX_TIME", columnList = "time", unique = false)
        }, comment = "스케줄")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleJpo {
    //
    @Id
    @Column(columnDefinition = "varchar(36)", comment = "식별자")
    private String scheduleId;
    @Column(comment = "메시지 타입 이름")
    private String typeName;
    @Column(columnDefinition = "varchar(36)", comment = "메시지 식별자")
    private String identifier;
    @Lob
    @Column(columnDefinition = "LONGTEXT", comment = "메시지 내용(JSON)")
    private String payload;
    @Column(comment = "메시지 생성(발생) 일시")
    private long time;
    @Column(columnDefinition = "varchar(36)", comment = "스케줄러(파드명)")
    private String scheduler;

    public ScheduleJpo(Schedule schedule) {
        //
        this.scheduleId = schedule.getScheduleId();
        this.typeName = schedule.getTypeName();
        this.identifier = schedule.getIdentifier();
        this.payload = schedule.getPayload();
        this.time = schedule.getTime().getTime();
        this.scheduler = schedule.getScheduler();
    }

    public Schedule toSchedule() {
        //
        return new Schedule(this.scheduleId, this.typeName,
            this.identifier, this.payload, new Date(this.time),
            this.scheduler);
    }
}
