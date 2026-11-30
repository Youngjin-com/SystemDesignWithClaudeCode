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
public class PreliminaryDeleted extends AbstractedEvent {
    //
    private String preliminaryId;

    @Override
    public String identifier() {
        //
        return this.preliminaryId;
    }
}
