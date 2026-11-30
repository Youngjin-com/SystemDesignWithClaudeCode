package io.auction.preliminary.command;

import io.auction.Validatable;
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
public class VerifyPreliminary implements Validatable {
    //
    private String email;
    private String secret;

    public void validate() {
        //
        if (!EmailUtil.validate(email)) {
            throw new IllegalArgumentException(String.format("%s is not a valid email format.", email));
        }
        if (StringUtil.isEmpty(secret)) {
            throw new IllegalArgumentException("The secret is empty.");
        }
        if (secret.length() != 6) {
            throw new IllegalArgumentException("Secret must be 6 digits.");
        }
    }
}
