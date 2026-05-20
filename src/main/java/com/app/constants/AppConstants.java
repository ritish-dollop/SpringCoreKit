package com.app.constants;
public final class AppConstants {
    private AppConstants() {}
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX        = "Bearer ";
    public static final String ROLE_ADMIN           = "ROLE_ADMIN";
    public static final String ROLE_USER            = "ROLE_USER";
    public static final int    DEFAULT_PAGE         = 0;
    public static final int    DEFAULT_SIZE         = 20;
    public static final String DEFAULT_SORT_BY      = "createdAt";
    public static final String DEFAULT_SORT_DIR     = "desc";
    public static final String CACHE_USERS          = "users";
    public static final String CACHE_PRODUCTS       = "products";
    public static final String MSG_CREATED          = "Resource created successfully";
    public static final String MSG_UPDATED          = "Resource updated successfully";
    public static final String MSG_DELETED          = "Resource deleted successfully";
}