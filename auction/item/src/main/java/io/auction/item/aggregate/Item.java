package io.auction.item.aggregate;

import io.auction.item.command.*;
import io.auction.item.exception.NotConsignableException;
import io.auction.item.exception.NotReadyItemException;
import io.auction.language.IdName;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Item {
  /**
   * 영문 대/소문자와 숫자로 구성된 8자리
   */
  private String itemId;
  private String name;
  private String description;
  //
  private IdName seller;
  //
  private int price;
  private Policy policy;
  //
  private Lifecycle lifecycle;

  public Item(CreateItem command) {
    //
    this.itemId = command.getItemId();
    this.name = command.getName();
    this.description = command.getDescription();
    //
    this.seller = command.identity().toIdName();
    //
    this.price = 0;
    //
    this.lifecycle = Lifecycle.Ready;
  }

  public void changePrice(ChangeCurrentPrice command) {
    //
    this.price = command.getPrice();
  }

  public void consign(Consign command) {
    //
    if (!this.policy.consignable()) {
        throw new NotConsignableException();
    }

    this.lifecycle = Lifecycle.Open;
  }

  public void withdraw(Withdraw command) {
    //
    this.lifecycle = Lifecycle.Ready;
  }

  public void changePolicy(ChangePolicy command) {
    //
      if (this.lifecycle != Lifecycle.Ready) {
          throw new NotReadyItemException("Policy can be changed only when the item is open");
      }
      this.policy = new Policy(command);
  }

  public void win(Win command) {
    //
    this.lifecycle = Lifecycle.Awarded;
    this.price = command.getPrice();
  }

  public void fail(Fail command) {
    //
    this.lifecycle = Lifecycle.Failed;
  }
}