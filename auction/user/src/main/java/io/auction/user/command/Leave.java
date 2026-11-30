package io.auction.user.command;

import io.auction.message.AbstractedCommand;
import io.auction.messaging.Event;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Leave extends AbstractedCommand {
  //
  private String userId;
}
