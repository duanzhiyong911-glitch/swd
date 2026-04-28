package com.swd.ljdw.general.exception;
/**
 * 基础异常
 * @author Leon
 * 2017年2月24日 下午4:54:56
 */
public class PushBaseException extends RuntimeException {
	private static final long serialVersionUID = 1L;


	public PushBaseException() {
		super(null, null, true, false);
	}

	public PushBaseException(String message) {
		super(message, null, true, false);
	}

	public PushBaseException(String message, Throwable cause) {
		super(message, cause);
	}

	public PushBaseException(Throwable cause) {
		super(cause);
	}

	public PushBaseException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}

	public PushBaseException(String code, String msg) {
		super(code+"%"+msg);
	}
}
