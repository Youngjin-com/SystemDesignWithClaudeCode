package io.auction.configuration.security.jwt;

import io.auction.language.Identity;
import io.auction.passport.command.SignIn;
import io.auction.passport.service.AuthenticationService;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class AuthenticateProvider implements AuthenticationProvider {
    //
    private final AuthenticationService authenticationService;

    public AuthenticateProvider(AuthenticationService authenticationService) {
        //
        this.authenticationService = authenticationService;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        //
        SignIn signIn = new SignIn(authentication.getName(), String.valueOf(authentication.getCredentials()));
        try {
            Identity identity = this.authenticationService.signIn(signIn);
            return new UsernamePasswordAuthenticationToken(new Identity(identity.id(), identity.email(), identity.name()), null, Collections.emptyList());
        } catch (IllegalStateException e) {
            throw new LockedException(e.getMessage());
        }
    }

    @Override
    public boolean supports(Class<?> clazz) {
        //
        return true;
    }
}

