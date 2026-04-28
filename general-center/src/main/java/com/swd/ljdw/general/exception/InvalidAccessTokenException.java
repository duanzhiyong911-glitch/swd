package com.swd.ljdw.general.exception;

/**
 * Access token 过期时的异常
 */
public class InvalidAccessTokenException extends ApiInvocationException {

    private static final String DEFAULT_ERROR_CODE = "-999";

    public InvalidAccessTokenException() {
        super(DEFAULT_ERROR_CODE, "Access token 无效。认证失败");
    }

    public InvalidAccessTokenException(String message) {
        super(DEFAULT_ERROR_CODE, "Access token 无效：" + message);
    }
}
