package com.deskmedia.exception;

/**
 * 其他异常
 */
public class SendImgException extends RuntimeException {


    private static final long serialVersionUID = 1L;

    public SendImgException() {
        super();
    }

    public SendImgException(String message, Throwable cause,
                            boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public SendImgException(String message, Throwable cause) {
        super(message, cause);
    }

    public SendImgException(String message) {
        super(message);
    }

    public SendImgException(Throwable cause) {
        super(cause);
    }

}
