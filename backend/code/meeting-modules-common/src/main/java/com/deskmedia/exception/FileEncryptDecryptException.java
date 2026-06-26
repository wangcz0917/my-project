package com.deskmedia.exception;

/**
 * 文件加密解密异常
 */
public class FileEncryptDecryptException extends RuntimeException {


    private static final long serialVersionUID = 1L;

    public FileEncryptDecryptException() {
        super();
    }

    public FileEncryptDecryptException(String message, Throwable cause,
                                       boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public FileEncryptDecryptException(String message, Throwable cause) {
        super(message, cause);
    }

    public FileEncryptDecryptException(String message) {
        super(message);
    }

    public FileEncryptDecryptException(Throwable cause) {
        super(cause);
    }

}
