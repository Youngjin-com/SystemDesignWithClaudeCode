package io.auction.preliminary.aggregate;

import io.auction.preliminary.command.VerifyPreliminary;
import io.auction.preliminary.exception.EmailAlreadyVerifiedException;
import io.auction.preliminary.exception.InvalidSecretException;
import io.auction.preliminary.exception.SecretExpiredException;
import io.auction.util.DateUtil;
import io.auction.util.SecretUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Secret {
    //
    private static final int SECRET_VALID_TIME = 3;
    //
    private String value;
    private long expireTime;
    private SecretState state;

    public Secret() {
        //
        this.value = SecretUtil.build();
        this.expireTime = DateUtil.addMinutes(SECRET_VALID_TIME);
        this.state = SecretState.Ready;
    }

    public static Secret verifiedSecret() {
        //
        String value = SecretUtil.build();
        long expireTime = DateUtil.addMinutes(SECRET_VALID_TIME);
        SecretState state = SecretState.Verified;

        return new Secret(value, expireTime, state);
    }

    public void verify(VerifyPreliminary command) {
        //
        if (state == SecretState.Verified) {
            throw new EmailAlreadyVerifiedException(command.getEmail());
        }

        long currentTime = System.currentTimeMillis();
        if (currentTime > this.expireTime) {
            throw new SecretExpiredException();
        }

        if (!value.equals(command.getSecret())) {
            throw new InvalidSecretException();
        }

        this.state = SecretState.Verified;
    }

    public void expire() {
        //
        this.state = SecretState.Expired;
    }
}
