package com.deskmedia.exception;


/**
 * Created with IntelliJ IDEA.
 * Description: 其他异常
 * @Author:chenjiacheng
 * @Date:2019/3/5 10:58
 */
public class ParamValidationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ParamValidationException() {
        super();
    }

    public ParamValidationException(String message, Throwable cause,
                                    boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public ParamValidationException(String message, Throwable cause) {
        super(message, cause);
    }

    public ParamValidationException(String message) {
        super(message);
    }

    public ParamValidationException(Throwable cause) {
        super(cause);
    }

}
