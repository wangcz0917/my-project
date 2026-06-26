package com.deskmedia.exception;



public class EsParamValidateException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EsParamValidateException() {
        super();
    }

    public EsParamValidateException(String message, Throwable cause,
                                    boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public EsParamValidateException(String message, Throwable cause) {
        super(message, cause);
    }

    public EsParamValidateException(String message) {
        super(message);
    }

    public EsParamValidateException(Throwable cause) {
        super(cause);
    }

}
