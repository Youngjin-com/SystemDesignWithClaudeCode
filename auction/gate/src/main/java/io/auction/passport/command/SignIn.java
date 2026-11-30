package io.auction.passport.command;

import io.auction.message.AbstractedCommand;
import io.auction.util.EmailUtil;
import io.auction.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SignIn extends AbstractedCommand {
    //
    private String email;
    private String password;

    public void validate() {
        //
        if (!EmailUtil.validate(email)) {
            throw new IllegalArgumentException(String.format("%s is not a valid email format.", email));
        }
        if (StringUtil.isEmpty(password)) {
            throw new IllegalArgumentException("The password is empty.");
        }
    }
}

