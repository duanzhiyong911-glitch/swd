package com.swd.ljdw.general.exception;

import lombok.Getter;

/**
 * API接口调用失败时抛出的异常
 *
 */
@Getter
public class ApiInvocationException extends PushBaseException {

    private final String errorCode;
    private final String subErrorCode;
    private final String errorMessage;
    private final String subErrorMessage;

    public ApiInvocationException(String errorCode, String errorMessage) {
        super(String.format("接口调用失败。错误码：%s，错误消息：%s",
                nullAsHyphen(errorCode), nullAsHyphen(errorMessage)));
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.subErrorCode = null;
        this.subErrorMessage = null;
    }

    public ApiInvocationException(String errorCode, String errorMessage, String subErrorCode, String subErrorMessage) {
        super(String.format("接口调用失败。主错误：%s/%s，子错误：%s/%s",
                nullAsHyphen(errorCode), nullAsHyphen(errorMessage), nullAsHyphen(subErrorCode), nullAsHyphen(subErrorMessage)));
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.subErrorCode = subErrorCode;
        this.subErrorMessage = subErrorMessage;
    }

    private static String nullAsHyphen(String string) {
        if (string == null) {
            return "-";
        }
        return string;
    }
}
