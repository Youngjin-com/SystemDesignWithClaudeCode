package io.auction.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.util.matcher.RequestMatcher;

public class HeaderRequestMatcher implements RequestMatcher {
    //
    @Override
    public boolean matches(HttpServletRequest request) {
        //
        if (request.getHeader("command") == null &&
                request.getHeader("query") == null) {
            return false;
        }
        return true;
    }
}
