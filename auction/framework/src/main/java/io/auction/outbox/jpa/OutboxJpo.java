package io.auction.outbox.jpa;

import io.auction.message.AbstractedEvent;
import io.auction.util.JsonUtil;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "TB_OUTBOX", comment = "발행이벤트")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OutboxJpo {
    //
    @Id
    @Column(columnDefinition = "varchar(36)", comment = "식별자")
    private String messageId;
    @Column(columnDefinition = "varchar(100)", comment = "메시지타입이름")
    private String typeName;
    @Column(columnDefinition = "text", comment = "메시지내용(JSON)")
    private String payload;
    @Column(columnDefinition = "", comment = "메시지생성(발생)일시")
    private long time;
    //
    @Column(columnDefinition = "", comment = "메시지발생자")
    private String identity;
    //
    @Column(columnDefinition = "", comment = "이벤트브로커로전달여부")
    private boolean relayed;
    @Column(columnDefinition = "", comment = "미처리여부")
    private boolean skipped;
    //
    @Column(columnDefinition = "", comment = "버전")
    @Version
    private long revision;

    public OutboxJpo(AbstractedEvent event) {
        //
        this.messageId = event.messageId();
        this.typeName = event.getClass().getTypeName();
        this.payload = JsonUtil.toJson(event);
        this.time = event.time();
        //
        this.identity = event.identity() == null ? "{}" : JsonUtil.toJson(event.identity());
        //
        this.relayed = false;
        this.skipped = false;
    }

    public AbstractedEvent toEvent() {
        //
        return null;
    }
}
