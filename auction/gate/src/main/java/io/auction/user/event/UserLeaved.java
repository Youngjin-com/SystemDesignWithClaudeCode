package io.auction.user.event;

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
public class UserLeaved extends AbstractedEvent {
  //
  private String userId;

  @Override
  public String identifier() {
    //
    return this.userId;
  }

}
