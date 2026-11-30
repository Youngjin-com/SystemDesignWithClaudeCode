package io.auction.bid.store.jpa;

import io.auction.bid.aggregate.Lifecycle;
import io.auction.bid.aggregate.Policy;
import io.auction.language.Period;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "TB_ITEM_POLICY", comment = "입찰정책")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PolicyJpo {
    //
    @Id
    @Column(columnDefinition = "varchar(8)", comment = "상품식별자")
    private String itemId;
    //
    @Column(length = 30, comment = "라이프사이클")
    private String lifecycle;
    //
    @Column(comment = "최고입찰가")
    private int currentPrice;
    //
    @Column(comment = "시작가")
    private int minimumPrice;
    @Column(comment = "호가단위")
    private int increment;
    @Column(comment = "즉시구매가")
    private int buyNowPrice;
    //
    @Column(comment = "입찰시작시각")
    private long bidFrom;
    @Column(comment = "입찰종료시각")
    private long bidTo;

    public PolicyJpo(Policy policy) {
        //
        this.itemId = policy.getItemId();
        //
        this.lifecycle = policy.getLifecycle().toString();
        //
        this.currentPrice = policy.getCurrentPrice();
        //
        this.minimumPrice = policy.getMinimumPrice();
        this.increment = policy.getIncrement();
        this.buyNowPrice = policy.getBuyNowPrice();
        //
        this.bidFrom = policy.getPeriod().from();
        this.bidTo = policy.getPeriod().to();
    }

    public Policy toPolicy() {
        //
        return new Policy(this.itemId,
                Lifecycle.valueOf(this.lifecycle),
                this.currentPrice,
                this.minimumPrice, this.increment, this.buyNowPrice,
                new Period(this.bidFrom, this.bidTo));
    }
}
