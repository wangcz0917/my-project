package com.deskmedia.auth.exception;

public class WecahtUnboundException extends RuntimeException{

	private static final long serialVersionUID = 1L;

	public WecahtUnboundException() {
		super();
	}

	public WecahtUnboundException(String message, Throwable cause,
	                              boolean enableSuppression, boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}

	public WecahtUnboundException(String message, Throwable cause) {
		super(message, cause);
	}

	public WecahtUnboundException(String message) {
		super(message);
	}

	public WecahtUnboundException(Throwable cause) {
		super(cause);
	}

}
