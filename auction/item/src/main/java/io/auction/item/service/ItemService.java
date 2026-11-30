package io.auction.item.service;

import io.auction.item.aggregate.Item;
import io.auction.item.command.*;
import io.auction.item.event.ItemConsigned;
import io.auction.item.event.ItemFailed;
import io.auction.item.event.ItemAwarded;
import io.auction.item.event.ItemWithdrew;
import io.auction.item.query.QueryItem;
import io.auction.item.query.QuerySellerItems;
import io.auction.item.store.ItemStore;
import io.auction.outbox.Outbox;
import io.auction.paging.Pagination;
import org.springframework.stereotype.Service;

@Service
public class ItemService {
  //
  private final ItemStore itemStore;
  //
  private final Outbox outbox;

  public ItemService(ItemStore itemStore,
                     Outbox outbox) {
    //
    this.itemStore = itemStore;
    this.outbox = outbox;
  }

  /**
   * 상품을 등록한다.
   * @param command
   * @return
   */
  public String createItem(CreateItem command) {
    //
    String identifier = this.itemStore.generateIdentifier();
    command.setItemId(identifier);

    Item item = new Item(command);
    this.itemStore.create(item);

    return identifier;
  }

  /**
   * 상품을 조회한다.
   * @param query
   * @return
   */
  public Item queryItem(QueryItem query) {
    //
    return this.itemStore.query(query.getItemId());
  }

  /**
   * 판매자의 상품 목록을 조회한다.
   * @param query
   * @return
   */
  public Pagination<Item> querySellerItems(QuerySellerItems query) {
    //
    return this.itemStore.querySellerItems(query.getSellerId(), query.getPage(), query.getPageSize());
  }

  /**
   * 입찰규칙을 변경한다,
   * @param command
   */
  public void changePolicy(ChangePolicy command) {
    //
    Item item = this.itemStore.query(command.getItemId());
    item.changePolicy(command);
    this.itemStore.update(item);
  }

  /**
   * 경매를 위탁한다.
   * @param command
   */
  public void consign(Consign command) {
    //
    Item item = this.itemStore.query(command.getItemId());
    item.consign(command);
    this.itemStore.update(item);

    ItemConsigned itemConsigned = new ItemConsigned(item.getItemId(),
        item.getLifecycle().toString(),
        item.getPolicy().getMinimumPrice(),
        item.getPolicy().getIncrement(),
        item.getPolicy().getBuyNowPrice(),
        item.getPolicy().getPeriod());
    this.outbox.publish(itemConsigned);
  }

  /**
   * 경매 위탁을 취소한다.
   * @param command
   */
  public void withdraw(Withdraw command) {
    //
    Item item = this.itemStore.query(command.getItemId());
    item.withdraw(command);
    this.itemStore.update(item);

    ItemWithdrew itemWithdrew = new ItemWithdrew(item.getItemId(),
        item.getLifecycle().toString());
    this.outbox.publish(itemWithdrew);;
  }

  public void changeCurrentPrice(ChangeCurrentPrice command) {
    //
    Item item = this.itemStore.query(command.getItemId());
    item.changePrice(command);
    this.itemStore.update(item);
  }

  public void win(Win command) {
    //
    Item item = this.itemStore.query(command.getItemId());
    item.win(command);
    this.itemStore.update(item);

    ItemAwarded event = new ItemAwarded(item.getItemId());
    this.outbox.publish(event);;
  }

    public void fail(Fail command) {
        //
        Item item = this.itemStore.query(command.getItemId());
        item.fail(command);
        this.itemStore.update(item);

        ItemFailed event = new ItemFailed(item.getItemId());
        this.outbox.publish(event);;
    }

}
