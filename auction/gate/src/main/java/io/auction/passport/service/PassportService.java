package io.auction.passport.service;

import io.auction.outbox.Outbox;
import io.auction.passport.aggregate.Passport;
import io.auction.passport.command.*;
import io.auction.passport.event.PassportCreated;
import io.auction.passport.store.PassportStore;
import io.auction.security.PasswordUtil;
import io.auction.util.SecretUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PassportService {
    //
    private static final Logger logger = LoggerFactory.getLogger(PassportService.class);
    //
    private final PassportStore passportStore;
    //
    private final Outbox outbox;

    public PassportService(PassportStore passportStore,
                           Outbox outbox) {
        //
        this.passportStore = passportStore;
        this.outbox = outbox;
    }

    /**
     * 인증정보를 생성한다.
     * @param command
     */
    public void createPassport(CreatePassport command) {
        //
        String plainValue = SecretUtil.build();
        String encryptedValue = PasswordUtil.encrypt(plainValue);
        command.setPassword(encryptedValue);

        Passport passport = new Passport(command);
        this.passportStore.create(passport);

        this.outbox.publish(new PassportCreated(command.getPassportId(),
            command.getEmail(),
            command.getName()));
    }

    /**
     * 비밀번호를 변경한다.
     * @param command
     */
    public void changePassword(ChangePassword command) {
        //
        Passport passport = this.passportStore.query(command.getPassportId());
        passport.changePassword(command);
        this.passportStore.update(passport);
    }

    /**
     * 인증정보를 삭제한다.
     * @param command
     */
    public void deletePassport(DeletePassport command) {
        //
        this.passportStore.delete(command.getPassportId());
    }

}
