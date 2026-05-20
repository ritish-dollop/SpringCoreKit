package com.app.security.service;

import lombok.Builder;
import lombok.Getter;
import java.time.Instant;

/**
 * Immutable value object returned on every successful token issuance.
 *
 * accessToken  — short-lived, sent in Authorization header on every request
 * refreshToken — long-lived, sent only to /auth/refresh endpoint
 * accessExpiresAt  — let the client schedule a proactive refresh
 * refreshExpiresAt — let the client know when to force re-login
 */
@Getter
@Builder
public class JwtTokenPair {

    private final String  accessToken;
    private final String  refreshToken;
    private final String  tokenType;          // always "Bearer"
    private final Instant accessExpiresAt;
    private final Instant refreshExpiresAt;
    private final long    accessExpiresInMs;  // convenient for JS clients
}