package io.auction.passport.event;

import io.auction.message.AbstractedEvent;
import io.auction.messaging.Event;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Event(propagate = true)
public class PassportCreated extends AbstractedEvent {
    //
    private String passportId;
    //
    private String email;
    private String name;

    @Override
    public String identifier() {
        //
        return this.passportId;
    }
}
