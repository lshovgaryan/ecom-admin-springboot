package com.example.ecomadmin.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {
    @Value("${app.security.jwt.secret}")
    private String secret;
    @Value("${app.security.jwt.issuer}")
    private String issuer;
    @Value("${app.security.jwt.accessTtlMinutes}")
    private long accessTtlMinutes;

    private Key key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    public String generate(String subject, Map<String, Object> claims) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(accessTtlMinutes * 60);
        return Jwts.builder().setIssuer(issuer).setSubject(subject).addClaims(claims)
            .setIssuedAt(Date.from(now)).setExpiration(Date.from(exp)).signWith(key(), SignatureAlgorithm.HS256).compact();
    }
}
