package io.auction.inbox.jpa;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "TB_INBOX", comment = "수신이벤트")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InboxJpo {
    //
    @Id
    @Column(columnDefinition = "varchar(36)", comment = "식별자")
    private String messageId;
    @Column(columnDefinition = "varchar(100)", comment = "메시지타입이름")
    private String typeName;
    @Column(columnDefinition = "text", comment = "메시지내용(JSON)")
    private String payload;
    @Column(columnDefinition = "", comment = "메시지생성(발생)일시)")
    private long time;
    //
    @Column(columnDefinition = "", comment = "메시지발생자")
    private String identity;
    //
    @Column(columnDefinition = "", comment = "서비스로메시지전달여부")
    private boolean relayed;
    @Column(columnDefinition = "", comment = "미처리여부")
    private boolean skipped;
    //
    @Column(columnDefinition = "", comment = "버전")
    @Version
    private long revision;
}
