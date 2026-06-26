package com.slicing.exception;


/**
 * Created with IntelliJ IDEA.
 * Description: 其他异常
 * @Author:chenjiacheng
 * @Date:2019/3/5 10:58
 */
public class OtherException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public OtherException() {
        super();
    }

    public OtherException(String message, Throwable cause,
                          boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public OtherException(String message, Throwable cause) {
        super(message, cause);
    }

    public OtherException(String message) {
        super(message);
    }

    public OtherException(Throwable cause) {
        super(cause);
    }

}
