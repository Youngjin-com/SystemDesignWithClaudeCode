package io.auction.passport.aggregate;

import io.auction.passport.command.ChangePassword;
import io.auction.passport.command.CreatePassport;
import io.auction.passport.command.SignIn;
import io.auction.passport.exception.InvalidCurrentPasswordException;
import io.auction.security.PasswordUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Passport {
    //
    private static final Logger logger = LoggerFactory.getLogger(Passport.class);
    //
    private String passportId;
    private String email;
    private String name;
    private String password;
    //
    private long revision;

    public Passport(CreatePassport command) {
        //
        this.passportId = command.getPassportId();
        this.email = command.getEmail();
        this.name = command.getName();
        this.password = command.getPassword();
        //
        this.revision = 0;
    }

    public void changePassword(ChangePassword command) {
        //
        if (!PasswordUtil.matches(this.password, command.getCurrentPassword())) {
            throw new InvalidCurrentPasswordException();
        }
        this.password = PasswordUtil.encrypt(command.getNextPassword());
    }

    public void signIn(SignIn command) {
        //
        if (!this.password.equals(command.getPassword())) {
            throw new BadCredentialsException("Wrong Password");
        }
    }
}
