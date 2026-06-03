package com.cloudpos.framework.security;

import com.cloudpos.common.constant.SecurityConstants;
import com.cloudpos.common.exception.UnauthorizedException;
import com.cloudpos.framework.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final JwtProperties jwtProperties;

    public String createAccessToken(LoginUser loginUser) {
        Instant now = Instant.now();
        return Jwts.builder()
            .setSubject(loginUser.getUsername())
            .claim(SecurityConstants.AUTH_CLAIM_USER_ID, loginUser.getUserId())
            .claim(SecurityConstants.AUTH_CLAIM_TENANT_ID, loginUser.getTenantId())
            .claim(SecurityConstants.AUTH_CLAIM_USERNAME, loginUser.getUsername())
            .claim(SecurityConstants.AUTH_CLAIM_AUTHORITIES, loginUser.getAuthorityCodes())
            .setIssuedAt(Date.from(now))
            .setExpiration(Date.from(now.plus(jwtProperties.getAccessTokenExpireMinutes(), ChronoUnit.MINUTES)))
            .signWith(signingKey(), SignatureAlgorithm.HS256)
            .compact();
    }

    public String createRefreshToken(LoginUser loginUser) {
        Instant now = Instant.now();
        return Jwts.builder()
            .setSubject(loginUser.getUsername())
            .claim(SecurityConstants.AUTH_CLAIM_USER_ID, loginUser.getUserId())
            .claim(SecurityConstants.AUTH_CLAIM_TENANT_ID, loginUser.getTenantId())
            .setIssuedAt(Date.from(now))
            .setExpiration(Date.from(now.plus(jwtProperties.getRefreshTokenExpireDays(), ChronoUnit.DAYS)))
            .signWith(signingKey(), SignatureAlgorithm.HS256)
            .compact();
    }

    public Claims parseToken(String token) {
        try {
            return Jwts.parserBuilder()
                .setSigningKey(signingKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        } catch (Exception exception) {
            throw new UnauthorizedException("invalid or expired token");
        }
    }

    @SuppressWarnings("unchecked")
    public LoginUser buildLoginUser(String token) {
        Claims claims = parseToken(token);
        Object authoritiesObject = claims.get(SecurityConstants.AUTH_CLAIM_AUTHORITIES);
        List<String> authorities = authoritiesObject instanceof List ? (List<String>) authoritiesObject : List.of();
        return new LoginUser(
            claims.get(SecurityConstants.AUTH_CLAIM_USER_ID, Long.class),
            claims.get(SecurityConstants.AUTH_CLAIM_TENANT_ID, Long.class),
            claims.get(SecurityConstants.AUTH_CLAIM_USERNAME, String.class),
            "",
            claims.get(SecurityConstants.AUTH_CLAIM_USERNAME, String.class),
            1,
            authorities
        );
    }

    public Long getUserId(String token) {
        return parseToken(token).get(SecurityConstants.AUTH_CLAIM_USER_ID, Long.class);
    }

    private Key signingKey() {
        byte[] keyBytes = Decoders.BASE64.decode(java.util.Base64.getEncoder().encodeToString(jwtProperties.getSecret().getBytes()));
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
