package com.deskmedia.exception;



public class EsSearchException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EsSearchException() {
        super();
    }

    public EsSearchException(String message, Throwable cause,
                             boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public EsSearchException(String message, Throwable cause) {
        super(message, cause);
    }

    public EsSearchException(String message) {
        super(message);
    }

    public EsSearchException(Throwable cause) {
        super(cause);
    }

}
