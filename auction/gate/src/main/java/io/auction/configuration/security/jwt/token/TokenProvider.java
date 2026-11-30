package io.auction.configuration.security.jwt.token;

import io.auction.language.Identity;
import io.auction.util.JsonUtil;
import io.jsonwebtoken.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.Collections;
import java.util.Date;

@Component
public class TokenProvider {
    //
    private static final String secret = "1029374129561037481j21lk2j31029uw0fj";
    private String base64Secret = "";
    public static long tokenTime = 1000 * 60 * 60 * 2;
    public static long refreshTime = tokenTime * 2;

    public TokenProvider() {
        //
        this.base64Secret = Base64.getEncoder().encodeToString(secret.getBytes());
    }

    public Token createToken(Identity identity) {
        //
        Claims claims = Jwts.claims().setSubject(JsonUtil.toJson(identity)); // JWT payload 에 저장되는 정보단위

        Date now = new Date();

        long accessExpireTime = now.getTime() + tokenTime;
        String accessToken = Jwts.builder()
                .setClaims(claims) // 정보 저장
                .setIssuedAt(now) // 토큰 발행 시간 정보
                .setExpiration(new Date(accessExpireTime)) // 토큰 유효시각 설정
                .signWith(SignatureAlgorithm.HS256, base64Secret)  // 암호화 알고리즘과, secret 값
                .compact();

        String refreshToken = Jwts.builder()
                .setClaims(claims) // 정보 저장
                .setIssuedAt(now) // 토큰 발행 시간 정보
                .setExpiration(new Date(now.getTime() + refreshTime)) // 토큰 유효시각 설정
                .signWith(SignatureAlgorithm.HS256, base64Secret)  // 암호화 알고리즘과, secret 값
                .compact();

        return new Token(accessToken, refreshToken);
    }

    public boolean hasToken(HttpServletRequest request) {
        //
        String value = request.getHeader("Authorization");
        if (value == null) {
            return false;
        }
        return true;
    }

    public Authentication getAuthentication(String token) {
        //
        Identity identity = this.getIdentity(token);
        return new UsernamePasswordAuthenticationToken(new Identity(identity.id(), identity.email(), identity.name()),
                null, Collections.emptyList());
    }

    public Identity getIdentity(HttpServletRequest httpServletRequest) {
        //
        String token = this.resolveToken(httpServletRequest);
        return this.getIdentity(token);
    }

    public Identity getIdentity(String token) {
        //
        return JsonUtil.fromJson(Jwts.parser().setSigningKey(base64Secret).parseClaimsJws(token).getBody().getSubject(), Identity.class);
    }

    public void validateToken(String jwtToken) {
        //
        Jws<Claims> claims = Jwts.parser().setSigningKey(base64Secret).parseClaimsJws(jwtToken);
        if (claims.getBody().getExpiration().before(new Date())) {
            throw new ExpiredJwtException(null, claims.getBody(), "");
        }
    }

    public String resolveToken(HttpServletRequest request) {
        //
        String value = request.getHeader("Authorization");
        if (value == null) {
            throw new BadCredentialsException("");
        }

        return request.getHeader("Authorization").replace("Bearer ", "");
    }

}
