package com.deskmedia.exception;

public class EsUpdateConflictException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EsUpdateConflictException() {
        super();
    }

    public EsUpdateConflictException(String message, Throwable cause,
                              boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public EsUpdateConflictException(String message, Throwable cause) {
        super(message, cause);
    }

    public EsUpdateConflictException(String message) {
        super(message);
    }

    public EsUpdateConflictException(Throwable cause) {
        super(cause);
    }

}