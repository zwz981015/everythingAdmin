package com.everything.common.constant;

/**
 * Redis常量
 */
public class RedisConstant {
    private RedisConstant() {
    }

    public static final String TOKEN_PREFIX = "admin:token:";
    public static final String TOKEN_EXPIRE = "admin:token:expire:";
    public static final String USER_PERMISSIONS_PREFIX = "admin:user:permissions:";
    public static final String USER_MENUS_PREFIX = "admin:user:menus:";
    public static final String CONFIG_CACHE_PREFIX = "admin:config:cache:";
    public static final String CONFIG_KEYS_CACHE = "admin:config:keys";
    public static final String LOGIN_FAIL_COUNT = "admin:login:fail:count:";
    public static final String LOGIN_LOCK = "admin:login:lock:";
}
