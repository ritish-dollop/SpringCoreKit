package com.app.security.service;

import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.app.security.config.JwtProperties;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtProperties props;

    // ── Token pair ─────────────────────────────────────────────────────────

    /**
     * Generate a fresh access + refresh token pair for a user.
     * Call this on login and on every successful /auth/refresh.
     */
    public JwtTokenPair generateTokenPair(UserDetails user) {
        return generateTokenPair(new HashMap<>(), user);
    }

    /**
     * Generate a token pair with additional custom claims embedded in the
     * access token (e.g. userId, tenantId, plan).
     */
    public JwtTokenPair generateTokenPair(Map<String, Object> extraClaims,
                                          UserDetails user) {
        Instant now = Instant.now();

        // Embed roles as a claim so downstream services don't need the DB
        List<String> roles = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        Map<String, Object> accessClaims = new HashMap<>(extraClaims);
        accessClaims.put("roles", roles);
        accessClaims.put("type", "access");

        Map<String, Object> refreshClaims = new HashMap<>();
        refreshClaims.put("type", "refresh");

        String access  = buildToken(accessClaims,  user, props.getAccessTokenExpiryMs(),  now);
        String refresh = buildToken(refreshClaims, user, props.getRefreshTokenExpiryMs(), now);

        return JwtTokenPair.builder()
                .accessToken(access)
                .refreshToken(refresh)
                .tokenType("Bearer")
                .accessExpiresAt(now.plusMillis(props.getAccessTokenExpiryMs()))
                .refreshExpiresAt(now.plusMillis(props.getRefreshTokenExpiryMs()))
                .accessExpiresInMs(props.getAccessTokenExpiryMs())
                .build();
    }

    // ── Individual token generators ────────────────────────────────────────

    public String generateAccessToken(UserDetails user) {
        return generateTokenPair(user).getAccessToken();
    }

    public String generateAccessToken(Map<String, Object> extra, UserDetails user) {
        return generateTokenPair(extra, user).getAccessToken();
    }

    public String generateRefreshToken(UserDetails user) {
        return buildToken(Map.of("type", "refresh"), user,
                props.getRefreshTokenExpiryMs(), Instant.now());
    }

    // ── Validation ─────────────────────────────────────────────────────────

    /** True when signature is valid, token is not expired, and subject matches. */
    public boolean isTokenValid(String token, UserDetails user) {
        try {
            String subject = extractUsername(token);
            return subject.equals(user.getUsername()) && !isExpired(token);
        } catch (JwtException ex) {
            log.debug("Token invalid: {}", ex.getMessage());
            return false;
        }
    }

    /** True when the token carries type=refresh claim. */
    public boolean isRefreshToken(String token) {
        return "refresh".equals(extractClaim(token, c -> c.get("type", String.class)));
    }

    /** True when the token carries type=access claim. */
    public boolean isAccessToken(String token) {
        return "access".equals(extractClaim(token, c -> c.get("type", String.class)));
    }

    public boolean isExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Returns true when token expires within the given threshold (ms).
     * Useful for proactive refresh before the token actually expires.
     */
    public boolean isExpiringSoon(String token, long thresholdMs) {
        Date expiry = extractExpiration(token);
        return expiry.toInstant().isBefore(Instant.now().plusMillis(thresholdMs));
    }

    // ── Claim extraction ───────────────────────────────────────────────────

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public Instant extractExpirationInstant(String token) {
        return extractExpiration(token).toInstant();
    }

    public Date extractIssuedAt(String token) {
        return extractClaim(token, Claims::getIssuedAt);
    }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        Object roles = extractAllClaims(token).get("roles");
        if (roles instanceof List<?> list) {
            return list.stream().map(Object::toString).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        return resolver.apply(extractAllClaims(token));
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Parse token without throwing — returns empty Optional on any failure.
     * Useful for logging/metrics code that must not crash on bad input.
     */
    public Optional<Claims> tryExtractAllClaims(String token) {
        try {
            return Optional.of(extractAllClaims(token));
        } catch (JwtException ex) {
            return Optional.empty();
        }
    }

    // ── Private helpers ────────────────────────────────────────────────────

    private String buildToken(Map<String, Object> claims,
                              UserDetails user,
                              long expiryMs,
                              Instant now) {
        return Jwts.builder()
                .claims(claims)
                .subject(user.getUsername())
                .issuer(props.getIssuer())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(expiryMs)))
                .signWith(signingKey())
                .compact();
    }

    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(props.getSecret()));
    }
}