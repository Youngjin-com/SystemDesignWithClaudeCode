package io.auction.item.event;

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
public class ItemWithdrew extends AbstractedEvent {
  // 상품식별자
  private String itemId;
  //
  private String lifecycle;

  @Override
  public String identifier() {
    //
    return this.itemId;
  }
}
