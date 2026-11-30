package io.auction.configuration.security.jwt.token;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Token {
    //
    public static final String TOKEN_ACCESS = "auction:access:";
    public static final String TOKEN_REFRESH = "auction:refresh:";
    //
    private String access;
    private String refresh;
}
