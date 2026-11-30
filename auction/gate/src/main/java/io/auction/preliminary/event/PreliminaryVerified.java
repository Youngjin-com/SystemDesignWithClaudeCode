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
public class PreliminaryVerified extends AbstractedEvent {
    //
    private String preliminaryId;
    private String email;
    private String name;

    @Override
    public String identifier() {
        //
        return this.preliminaryId;
    }
}
