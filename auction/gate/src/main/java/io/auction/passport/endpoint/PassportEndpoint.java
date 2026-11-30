package io.auction.passport.endpoint;

import io.auction.configuration.security.jwt.token.Token;
import io.auction.configuration.security.jwt.token.TokenProvider;
import io.auction.context.RequestContext;
import io.auction.language.Identity;
import io.auction.passport.command.ChangePassword;
import io.auction.passport.service.PassportService;
import io.auction.security.EndpointAuthorize;
import io.auction.util.JsonUtil;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

@RestController
public class PassportEndpoint {
    //
    private final PassportService passportService;
    private final TokenProvider tokenProvider;
    private final RedisTemplate<String, String> redisTemplate;

    public PassportEndpoint(PassportService passportService,
                            TokenProvider tokenProvider,
                            RedisTemplate redisTemplate) {
        //
        this.passportService = passportService;
        this.tokenProvider = tokenProvider;
        this.redisTemplate = redisTemplate;
    }

    @EndpointAuthorize
    @PostMapping(value = { "/refresh" })
    public Token refresh() {
        //
        Identity identity = (Identity) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Token token = tokenProvider.createToken(identity);

        ValueOperations<String, String> valueOperations = redisTemplate.opsForValue();
        valueOperations.set(Token.TOKEN_ACCESS + identity.id(), JsonUtil.toJson(identity), TokenProvider.tokenTime, TimeUnit.MILLISECONDS);
        valueOperations.set(Token.TOKEN_REFRESH + identity.id(), token.getRefresh(), TokenProvider.refreshTime, TimeUnit.MILLISECONDS);

        return token;
    }

    @PatchMapping(headers = { "command=ChangePassword" })
    public void changePassword(@RequestBody ChangePassword command) {
        //
        String passportId = RequestContext.request.get().getIdentity().id();
        command.setPassportId(passportId);
        command.validate();
        this.passportService.changePassword(command);
    }
}
