package com.deskmedia.exception;


/**
 * 未登录
 * @author chenjiacheng
 * @since 2020/6/13 10:52
 */
public class UnauthenticatedException extends RuntimeException{

	private static final long serialVersionUID = 1L;

	public UnauthenticatedException() {
		super();
	}

	public UnauthenticatedException(String message, Throwable cause,
	                     boolean enableSuppression, boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}

	public UnauthenticatedException(String message, Throwable cause) {
		super(message, cause);
	}

	public UnauthenticatedException(String message) {
		super(message);
	}

	public UnauthenticatedException(Throwable cause) {
		super(cause);
	}

}
