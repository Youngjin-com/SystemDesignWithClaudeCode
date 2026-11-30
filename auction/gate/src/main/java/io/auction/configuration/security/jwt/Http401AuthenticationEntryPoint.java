package io.auction.configuration.security.jwt;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.www.BasicAuthenticationEntryPoint;

import java.io.IOException;

public class Http401AuthenticationEntryPoint extends BasicAuthenticationEntryPoint {
    //
    public Http401AuthenticationEntryPoint() {
        //
        this.setRealmName("FormBased");
    }

    @Override
    public void commence(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, AuthenticationException authenticationException) throws IOException {
        //
        httpServletResponse.setHeader("WWW-Authenticate", "FormBased");
        httpServletResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, authenticationException.getMessage());
    }
}

