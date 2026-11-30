package io.auction.bid.event;

import io.auction.message.AbstractedEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Won extends AbstractedEvent {
  //
  private String itemId;
  private int price;

  @Override
  public String identifier() {
    //
    return this.itemId;
  }

}
