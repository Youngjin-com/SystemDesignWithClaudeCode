package io.auction.item.proxy;

import io.auction.bid.aggregate.Policy;
import org.jspecify.annotations.NonNull;

public interface ItemProxy {
  /**
   * item 서비스에서 입찰 상품을 조회하여 입찰 정책을 반환한다.
   * @param itemId
   * @return
   */
  @NonNull Policy queryPolicy(String itemId);

  /**
   * item 서비스에서 입찰 상품을 조회하여 입찰 정책을 반환한다.
   * @param itemKey
   * @return
   */
  @NonNull Policy queryPolicyByKey(String itemKey);
}
