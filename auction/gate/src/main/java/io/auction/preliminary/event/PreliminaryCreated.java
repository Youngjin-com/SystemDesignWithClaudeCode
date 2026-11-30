package io.auction.preliminary.event;

import io.auction.message.AbstractedEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PreliminaryCreated extends AbstractedEvent {
    //
    private String preliminaryId;
    private String email;
    private String name;
    //
    private String secret;
    private long expireTime;

    @Override
    public String identifier() {
        //
        return this.preliminaryId;
    }
}
