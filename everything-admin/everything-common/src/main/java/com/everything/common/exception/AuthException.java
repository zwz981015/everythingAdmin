package com.everything.common.exception;

/**
 * 认证异常
 */
public class AuthException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final int code;

    public AuthException() {
        super("认证异常");
        this.code = 401;
    }

    public AuthException(String message) {
        super(message);
        this.code = 401;
    }

    public AuthException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
