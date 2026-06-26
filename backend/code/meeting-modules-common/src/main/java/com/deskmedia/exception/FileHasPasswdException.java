package com.deskmedia.exception;

/**
 * 文件携带密码异常
 */
public class FileHasPasswdException extends RuntimeException {


    private static final long serialVersionUID = 1L;

    public FileHasPasswdException() {
        super();
    }

    public FileHasPasswdException(String message, Throwable cause,
                                  boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public FileHasPasswdException(String message, Throwable cause) {
        super(message, cause);
    }

    public FileHasPasswdException(String message) {
        super(message);
    }

    public FileHasPasswdException(Throwable cause) {
        super(cause);
    }

}
