package io.auction.item.endpoint;

import io.auction.item.aggregate.Item;
import io.auction.item.command.*;
import io.auction.item.query.QueryItem;
import io.auction.item.query.QuerySellerItems;
import io.auction.item.service.ItemService;
import io.auction.paging.Pagination;
import io.auction.security.EndpointAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class ItemEndpoint {
  //
  private final ItemService itemService;

  public ItemEndpoint(ItemService itemService) {
    //
    this.itemService = itemService;
  }

  @EndpointAuthorize(roles = { ItemRole.Seller })
  @PostMapping(value = {"", "/"}, headers = { "command=CreateItem" })
  public String createItem(@RequestBody CreateItem command) {
    //
    command.validate();
    return this.itemService.createItem(command);
  }

  @EndpointAuthorize(anonymous = true)
  @GetMapping(value = "/{itemId}", headers = { "query=QueryItem" })
  public Item queryItem(@PathVariable("itemId") String itemId) {
    //
    QueryItem query = new QueryItem(itemId);
    return this.itemService.queryItem(query);
  }

  @EndpointAuthorize(anonymous = true)
  @PatchMapping(value = "/{itemId}/policy", headers = { "command=ChangePolicy" })
  public void changePolicy(@PathVariable String itemId,
                           @RequestBody ChangePolicy command) {
    //
    command.setItemId(itemId);
    command.validate();
    this.itemService.changePolicy(command);
  }

  @EndpointAuthorize(roles = { ItemRole.Seller })
  @PatchMapping(value = "/{itemId}", headers = { "command=Consign" })
  public void consign(@PathVariable String itemId,
                      @RequestBody Consign command) {
    //
    command.setItemId(itemId);
    command.validate();
    this.itemService.consign(command);
  }

  @EndpointAuthorize(roles = { ItemRole.Seller })
  @PatchMapping(value = "/{itemId}", headers = { "command=Withdraw" })
  public void withdraw(@PathVariable String itemId,
                       @RequestBody Withdraw command) {
    //
    command.setItemId(itemId);
    command.validate();
    this.itemService.withdraw(command);
  }

  @EndpointAuthorize(roles = { ItemRole.Administrator })
  @GetMapping(value = "", headers = { "query=QuerySellerItems" })
  public Pagination<Item> querySellerItems(@RequestParam(defaultValue = "") String sellerId,
                                           @RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int pageSize) {
    //
    QuerySellerItems query = new QuerySellerItems(sellerId, page, pageSize);
    query.validate();
    return this.itemService.querySellerItems(query);
  }

}
