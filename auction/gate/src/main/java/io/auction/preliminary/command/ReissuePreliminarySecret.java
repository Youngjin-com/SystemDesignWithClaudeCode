package io.auction.preliminary.command;

import io.auction.Validatable;
import io.auction.util.EmailUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReissuePreliminarySecret implements Validatable {
    //
    private String email;

    public void validate() {
        //
        if (!EmailUtil.validate(email)) {
            throw new IllegalArgumentException(String.format("%s is not a valid email format.", email));
        }
    }
}
