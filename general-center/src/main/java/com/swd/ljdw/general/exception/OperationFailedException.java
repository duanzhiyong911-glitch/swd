package com.swd.ljdw.general.exception;


/**
 * 操作执行失败时抛出的异常。对于正常操作时不会发生异常，但可能会有其它地方标识处理失败时，可抛出此异常触发失败
 */
public class OperationFailedException extends RuntimeException {

    public OperationFailedException() {
    }

    public OperationFailedException(String message) {
        super(message);
    }

    public OperationFailedException(String message, Throwable cause) {
        super(message, cause);
    }

    public OperationFailedException(Throwable cause) {
        super(cause);
    }

    public OperationFailedException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
