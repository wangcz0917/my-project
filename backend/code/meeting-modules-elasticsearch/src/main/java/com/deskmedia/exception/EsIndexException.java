package com.deskmedia.exception;



public class EsIndexException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EsIndexException() {
        super();
    }

    public EsIndexException(String message, Throwable cause,
                            boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public EsIndexException(String message, Throwable cause) {
        super(message, cause);
    }

    public EsIndexException(String message) {
        super(message);
    }

    public EsIndexException(Throwable cause) {
        super(cause);
    }

}
