package com.swd.ljdw.base.core.exception;

/**
 * 申请访问令牌自定义异常
 * @author LiuYadai 2022年12月20日17:18:31
 */
public class OAuth2AccessTokenException extends RuntimeException {

    public OAuth2AccessTokenException() {
    }

    public OAuth2AccessTokenException(String message) {
        super(message);
    }

}
