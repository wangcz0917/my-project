package com.deskmedia.exception;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 自定义异常
 *
 * @author Jun
 */
public class BaseException extends RuntimeException implements Serializable {

    private static final long serialVersionUID = 1L;

    @Setter
    @Getter
    private String msg;



    public BaseException(String msg) {
        super(msg);
        this.msg = msg;
    }

    public BaseException(String msg, Throwable e) {
        super(msg, e);
        this.msg = msg;
    }


}
