package io.auction.outbox;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KafkaMessage {
    //
    private String messageId;
    //
    private String typeName;
    private String payload;
    private long time;
}
