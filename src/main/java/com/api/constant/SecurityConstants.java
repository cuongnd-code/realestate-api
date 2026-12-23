package com.api.constant;

/** Các hằng số bảo mật dùng chung cho JWT và Spring Security. */
public final class SecurityConstants {
    public static final String TOKEN_TYPE = "Bearer";
    public static final String BEARER_PREFIX = TOKEN_TYPE + " ";
    public static final String DEFAULT_ROLE = "ROLE_USER";

    private SecurityConstants() {}
}
