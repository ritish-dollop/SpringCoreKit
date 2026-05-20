package com.app.security.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "common.security.jwt")
public class JwtProperties {

    /** Base64-encoded HMAC-SHA-256 secret (generate with: openssl rand -base64 64) */
    private String secret = "changeme-replace-with-strong-base64-secret-min-32-bytes";

    private long accessTokenExpiryMs  = 900_000L;       // 15 min
    private long refreshTokenExpiryMs = 604_800_000L;   // 7 days

    private String headerName   = "Authorization";
    private String tokenPrefix  = "Bearer ";
    private String issuer       = "spring-common-lib";
}