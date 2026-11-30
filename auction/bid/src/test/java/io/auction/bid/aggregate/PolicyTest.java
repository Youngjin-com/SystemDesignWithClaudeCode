package io.auction.bid.aggregate;

import io.auction.bid.command.BidToItem;
import io.auction.bid.command.ChangeCurrentPrice;
import io.auction.bid.command.ChangePolicy;
import io.auction.bid.command.CreatePolicy;
import io.auction.bid.exception.*;
import io.auction.language.Period;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PolicyTest {

  @Test
  @DisplayName("CreatePolicy 커맨드로 Policy 생성 확인")
  void constructor_WithCreatePolicy_Success() {
    String itemId = "item1";
    Lifecycle lifecycle = Lifecycle.Open;
    int minimumPrice = 1000;
    int increment = 500;
    int buyNowPrice = 10000;
    Period period = new Period(System.currentTimeMillis() - 10000, System.currentTimeMillis() + 10000);

    CreatePolicy command = new CreatePolicy(itemId, lifecycle, minimumPrice, increment, buyNowPrice, period);
    Policy policy = new Policy(command);

    assertEquals(itemId, policy.getItemId());
    assertEquals(lifecycle, policy.getLifecycle());
    assertEquals(0, policy.getCurrentPrice());
    assertEquals(minimumPrice, policy.getMinimumPrice());
    assertEquals(increment, policy.getIncrement());
    assertEquals(buyNowPrice, policy.getBuyNowPrice());
    assertEquals(period, policy.getPeriod());
  }

  @Test
  @DisplayName("lifecycle이 Open이 아닌 경우 NotOpenException 발생")
  void biddable_LifecycleNotOpen_ThrowsException() {
    Policy policy = new Policy();
    policy.setLifecycle(Lifecycle.Ready);
    policy.setPeriod(new Period(System.currentTimeMillis() - 10000, System.currentTimeMillis() + 10000));
    policy.setIncrement(1000);

    BidToItem command = new BidToItem("item1", 5000);

    assertThrows(NotOpenException.class, () -> policy.biddable(command));
  }

  @Test
  @DisplayName("period가 과거인 경우 NotBiddingTimeException 발생")
  void biddable_PeriodPast_ThrowsException() {
      Policy policy = new Policy();
      policy.setLifecycle(Lifecycle.Open);
      long now = System.currentTimeMillis();
      policy.setPeriod(new Period(now - 20000, now - 10000));
      policy.setIncrement(1000);

      BidToItem command = new BidToItem("item1", 5000);

      assertThrows(NotBiddingTimeException.class, () -> policy.biddable(command));
  }

  @Test
  @DisplayName("period가 미래인 경우 NotBiddingTimeException 발생")
  void biddable_PeriodFuture_ThrowsException() {
      Policy policy = new Policy();
      policy.setLifecycle(Lifecycle.Open);
      long now = System.currentTimeMillis();
      policy.setPeriod(new Period(now + 10000, now + 20000));
      policy.setIncrement(1000);

      BidToItem command = new BidToItem("item1", 5000);

      assertThrows(NotBiddingTimeException.class, () -> policy.biddable(command));
  }

  @Test
  @DisplayName("입찰 금액이 최소 입찰금액(minimumPrice) 이하인 경우 MinimumBidingPriceException 발생")
  void biddable_BidPriceLessOrEqualMinimumPrice_ThrowsException() {
      Policy policy = new Policy();
      policy.setLifecycle(Lifecycle.Open);
      policy.setPeriod(new Period(System.currentTimeMillis() - 10000, System.currentTimeMillis() + 10000));
      policy.setMinimumPrice(1000);
      policy.setCurrentPrice(0);
      policy.setIncrement(500);

      // 최소가보다 작은 경우
      assertThrows(MinimumBiddingPriceException.class, () -> policy.biddable(new BidToItem("item1", 500)));
      // 최소가와 같은 경우
      assertThrows(MinimumBiddingPriceException.class, () -> policy.biddable(new BidToItem("item1", 1000)));
  }

  @Test
  @DisplayName("현재 가격이 0원일 때 입찰하면 BidingPriceException 발생 (로직 확인용)")
  void biddable_CurrentPriceIsZero_ThrowsException() {
      Policy policy = new Policy();
      policy.setLifecycle(Lifecycle.Open);
      policy.setPeriod(new Period(System.currentTimeMillis() - 10000, System.currentTimeMillis() + 10000));
      policy.setMinimumPrice(1000);
      policy.setCurrentPrice(0);
      policy.setIncrement(500);

      BidToItem command = new BidToItem("item1", 1500);

      // Policy.java:72: if (this.currentPrice == 0 || command.getBidPrice() <= this.currentPrice)
      assertThrows(BiddingPriceException.class, () -> policy.biddable(command));
  }

  @Test
  @DisplayName("입찰 금액이 현재 가격과 같거나 적은 경우 BidingPriceException 발생")
  void biddable_BidPriceLessOrEqualCurrentPrice_ThrowsException() {
      Policy policy = new Policy();
      policy.setLifecycle(Lifecycle.Open);
      policy.setPeriod(new Period(System.currentTimeMillis() - 10000, System.currentTimeMillis() + 10000));
      policy.setMinimumPrice(1000);
      policy.setCurrentPrice(5000);
      policy.setIncrement(1000);

      // 같은 경우
      assertThrows(BiddingPriceException.class, () -> policy.biddable(new BidToItem("item1", 5000)));
      // 적은 경우
      assertThrows(BiddingPriceException.class, () -> policy.biddable(new BidToItem("item1", 4000)));
  }

  @Test
  @DisplayName("입찰 금액이 increment 단위와 맞지 않는 경우 IncrementalPriceException 발생")
  void biddable_BidPriceNotMatchingIncrement_ThrowsException() {
      Policy policy = new Policy();
      policy.setLifecycle(Lifecycle.Open);
      policy.setPeriod(new Period(System.currentTimeMillis() - 10000, System.currentTimeMillis() + 10000));
      policy.setMinimumPrice(1000);
      policy.setCurrentPrice(4000);
      policy.setIncrement(1000);

      BidToItem command = new BidToItem("item1", 5500);

      assertThrows(IncrementalPriceException.class, () -> policy.biddable(command));
  }

  @Test
  @DisplayName("정상적인 입찰 조건인 경우 예외 미발생")
  void biddable_ValidConditions_Success() {
      Policy policy = new Policy();
      policy.setLifecycle(Lifecycle.Open);
      policy.setPeriod(new Period(System.currentTimeMillis() - 10000, System.currentTimeMillis() + 10000));
      policy.setMinimumPrice(1000);
      policy.setCurrentPrice(4000);
      policy.setIncrement(1000);

      BidToItem command = new BidToItem("item1", 5000);

      assertDoesNotThrow(() -> policy.biddable(command));
  }

  @Test
  @DisplayName("canBuyNow: 현재 가격이 즉시구매가보다 낮으면 true, 같거나 높으면 false")
  void canBuyNow_Tests() {
      Policy policy = new Policy();
      policy.setBuyNowPrice(10000);

      // 낮은 경우
      policy.setCurrentPrice(9000);
      assertTrue(policy.canBuyNow());

      // 같은 경우
      policy.setCurrentPrice(10000);
      assertFalse(policy.canBuyNow());

      // 높은 경우
      policy.setCurrentPrice(11000);
      assertFalse(policy.canBuyNow());
  }

  @Test
  @DisplayName("changeCurrentPrice: 현재 가격 변경 확인")
  void changeCurrentPrice_Success() {
      Policy policy = new Policy();
      policy.setCurrentPrice(4000);

      policy.changeCurrentPrice(new ChangeCurrentPrice("item1", 5000));

      assertEquals(5000, policy.getCurrentPrice());
  }

  @Test
  @DisplayName("changePolicy: 라이프사이클 변경 확인")
  void changePolicy_Success() {
      Policy policy = new Policy();
      policy.setLifecycle(Lifecycle.Ready);

      policy.changePolicy(new ChangePolicy("item1", Lifecycle.Open));

      assertEquals(Lifecycle.Open, policy.getLifecycle());
  }
}
