package io.auction.bid.store.jpa;

import io.auction.bid.aggregate.Bid;
import io.auction.bid.aggregate.State;
import io.auction.language.IdName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "TB_BID", comment = "입찰")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BidJpo {
    //
    @Id
    @Column(comment = "입찰식별자")
    private String bidId;
    @Column(columnDefinition = "varchar(8)", comment = "상품식별자")
    private String itemId;
    @Column(comment = "입찰가격")
    private int bidPrice;
    @Column(comment = "입찰시각")
    private LocalDateTime bidTime;
    @Column(comment = "상태(활성/비활성)")
    private String state;
    @Column(comment = "입찰자식별자")
    private String bidderId;
    @Column(comment = "입찰자명")
    private String bidderName;

    public BidJpo(Bid bid) {
        //
        this.bidId = bid.getBidId();
        //
        this.itemId = bid.getItemId();
        this.bidPrice = bid.getBidPrice();
        this.bidTime = bid.getBidTime();
        //
        this.state = bid.getState().toString();
        //
        this.bidderId = bid.getBidder().id();
        this.bidderName = bid.getBidder().name();
    }

    public Bid toBid() {
        //
        return new Bid(this.bidId,
                this.itemId, this.bidPrice, this.bidTime,
                State.valueOf(this.state),
                new IdName(this.bidderId, this.bidderName));
    }
}
