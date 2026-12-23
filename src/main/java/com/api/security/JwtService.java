package com.api.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtService {
    private final SecretKey key;
    private final Duration normalTtl;
    private final Duration rememberTtl;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-minutes}") long minutes,
                      @Value("${app.jwt.remember-me-days}") long days) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.normalTtl = Duration.ofMinutes(minutes);
        this.rememberTtl = Duration.ofDays(days);
    }

    public Duration ttl(boolean rememberMe) { return rememberMe ? rememberTtl : normalTtl; }

    public String generate(Long userId, boolean rememberMe) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .issuedAt(now)
                .expiration(new Date(now.getTime() + ttl(rememberMe).toMillis()))
                .signWith(key)
                .compact();
    }

    /** Trả về userId; ném exception nếu token sai hoặc hết hạn. */
    public Long parseUserId(String token) {
        String sub = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload().getSubject();
        return Long.valueOf(sub);
    }
}
