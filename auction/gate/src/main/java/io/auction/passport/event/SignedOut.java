package io.auction.passport.event;

import io.auction.message.AbstractedEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SignedOut extends AbstractedEvent {
    //
    private String passportId;

    @Override
    public String identifier() {
        //
        return this.passportId;
    }
}
