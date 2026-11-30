package io.auction.preliminary.command;

import io.auction.Validatable;
import jodd.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExpireSecret implements Validatable {
    //
    private String preliminaryId;

    public void validate() {
        //
        if (StringUtil.isEmpty(preliminaryId)) {
            throw new IllegalArgumentException("The preliminaryId is empty.");
        }
    }
}
