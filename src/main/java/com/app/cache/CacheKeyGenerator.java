package com.app.cache;

/**
 * Builds consistent, namespaced Redis keys so different services
 * never clash. Pattern: {prefix}:{entity}:{id}
 *
 * Usage:
 *   CacheKeyGenerator.of("users", userId)    → "users:42"
 *   CacheKeyGenerator.of("otp", phone)       → "otp:+919876543210"
 */
public final class CacheKeyGenerator {

    private CacheKeyGenerator() {}

    public static String of(String prefix, Object id) {
        return prefix + ":" + id;
    }

    public static String of(String prefix, Object... parts) {
        StringBuilder sb = new StringBuilder(prefix);
        for (Object p : parts) sb.append(":").append(p);
        return sb.toString();
    }

    /** Wildcard pattern for deleteByPattern(), e.g. "users:*" */
    public static String pattern(String prefix) {
        return prefix + ":*";
    }
}