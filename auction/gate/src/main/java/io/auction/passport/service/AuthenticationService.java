package io.auction.passport.service;

import io.auction.language.Identity;
import io.auction.outbox.Outbox;
import io.auction.passport.aggregate.Passport;
import io.auction.passport.command.SignIn;
import io.auction.passport.command.SignOut;
import io.auction.passport.event.SignedIn;
import io.auction.passport.event.SignedOut;
import io.auction.passport.store.PassportStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthenticationService {
    //
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);
    //
    private final PassportStore passportStore;
    //
    private final Outbox outbox;

    public AuthenticationService(PassportStore passportStore,
                                 Outbox outbox) {
        //
        this.passportStore = passportStore;
        this.outbox = outbox;
    }

    /**
     * 인증한다.
     * @param command
     * @return
     */
    public Identity signIn(SignIn command) {
        //
        Passport passport = this.passportStore.queryEmailPassport(command.getEmail());
        passport.signIn(command);

        SignedIn event = new SignedIn(passport.getPassportId());
        this.outbox.publish(event);

        return new Identity(passport.getPassportId(), passport.getEmail(), passport.getName());
    }

    /**
     * 인증을 만료 시킨다.
     * @param command
     */
    public void signOut(SignOut command) {
        //
        this.outbox.publish(new SignedOut(command.getPassportId()));
    }
}
