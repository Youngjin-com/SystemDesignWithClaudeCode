package io.auction.item.aggregate;

import io.auction.item.command.ChangePolicy;
import io.auction.language.Period;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Policy {
    // 시작가, 호가단위, 즉시구매가
    private int minimumPrice;
    private int increment;
    private int buyNowPrice;
    // 경매기간
    private Period period;

    public Policy(ChangePolicy command) {
        //
        this.minimumPrice = command.getMinimumPrice();
        this.increment = command.getIncrement();
        this.buyNowPrice = command.getBuyNowPrice();
        //
        this.period = command.getPeriod();
    }

    /**
     * 입찰 의뢰가 가능한지 검사한다.
     * @return
     */
    public boolean consignable() {
        //
        if (!this.period.between()) {
            return false;
        }

        if (this.minimumPrice >= this.buyNowPrice) {
            return false;
        }

        if (this.increment <= 0) {
            return false;
        }

        return true;
    }

}
