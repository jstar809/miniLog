package com.asdf.minilog.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.io.Serializable;
import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class JwtUtill implements Serializable {
    private static final long serialVerionUID = 1L;

    public static final long JWT_VALID = 5 * 60 * 60;

    @Value("${jwt.secret}")
    private String secrit;

    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, (claims) -> claims.getSubject());
    }

    public Long getUserIdFromToken(String token) {
        String jwt;

        if (token.startsWith("Bearer ")) {
            jwt = token.substring(7);
        } else {
            jwt = token;
        }

        return getClaimFromToken(token, (claims) -> claims.get("userId", Long.class));
    }

    public Date getExpDateFromToken(String token) {
        return getClaimFromToken(token, (claims) -> claims.getExpiration());
    }

    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsTFunction) {
        Claims claims = getAllClaimsFromToken(token);
        return claimsTFunction.apply(claims);
    }

    public Claims getAllClaimsFromToken(String token) {
        Key signKey =
                new SecretKeySpec(
                        Base64.getDecoder().decode(secrit), SignatureAlgorithm.HS256.getJcaName());
        return Jwts.parserBuilder().setSigningKey(signKey).build().parseClaimsJws(token).getBody();
    }

    public boolean isTokenExpired(String token) {
        Date expDate = getExpDateFromToken(token);
        return expDate.before(new Date());
    }

    public String gennerateToken(UserDetails userDetails, Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + JWT_VALID * 1000))
                .signWith(
                        new SecretKeySpec(
                                Base64.getDecoder().decode(secrit),
                                SignatureAlgorithm.HS256.getJcaName()))
                .compact();
    }

    public Boolean valiDateToken(String token, UserDetails userDetails) {
        return getUsernameFromToken(token).equals(userDetails.getUsername())
                && isTokenExpired(token);
    }
}
