package com.deskmedia.exception;

/**
 * 阿里云语音发送异常
 * 该异常一般为调用阿里云接口失败抛出，异常信息尽量不要暴露
 * @author chenjiacheng
 * @since 2020/7/6 13:51
 */
public class AliyunCallException extends RuntimeException{

	public AliyunCallException() {
		super();
	}

	public AliyunCallException(String message, Throwable cause,
	                      boolean enableSuppression, boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}

	public AliyunCallException(String message, Throwable cause) {
		super(message, cause);
	}

	public AliyunCallException(String message) {
		super(message);
	}

	public AliyunCallException(Throwable cause) {
		super(cause);
	}

}
