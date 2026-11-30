package io.auction.preliminary.command;

import io.auction.util.EmailUtil;
import jodd.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateVerifiedPreliminary {
    //
    private String email;
    private String name;
    //
    private transient String preliminaryId;

    public void validate() {
        //
        if (!EmailUtil.validate(email)) {
            throw new IllegalArgumentException(String.format("%s is not a valid email format.", email));
        }
        if (StringUtil.isEmpty(name)) {
            throw new IllegalArgumentException("The name is empty.");
        }
    }
}
