package com.deskmedia.exception;



public class EsOperateException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EsOperateException() {
        super();
    }

    public EsOperateException(String message, Throwable cause,
                              boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public EsOperateException(String message, Throwable cause) {
        super(message, cause);
    }

    public EsOperateException(String message) {
        super(message);
    }

    public EsOperateException(Throwable cause) {
        super(cause);
    }

}
