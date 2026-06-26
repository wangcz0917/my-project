package com.deskmedia.vo.websocket;

import lombok.Data;

/**
 * 返回结果
 *
 * @param <T>
 * @author Jun -> 2019/7/31 9:45
 */
@Data
public class Result<T>  {

    /**
     * 成功
     */
    public static final int SUCCESS = 0;
    /**
     * 失败
     */
    public static final int FAIL = 1;

    private int code = SUCCESS;
    private String msg = "success";
    private T data;

    public Result(int code) {
        this.code = code;
    }

    public Result(String msg) {
        this.msg = msg;
    }

    public Result(T data) {
        this.data = data;
    }

    public Result(Throwable e) {
        this.msg = e.getMessage();
        this.code = FAIL;
    }

    public static Result ok() {
        return new Result(SUCCESS);
    }

    public static Result ok(String msg) {
        return new Result<>(msg);
    }

    public static Result ok(Object data) {
        return new Result<>(data);
    }

    public static Result fail() {
        return new Result(FAIL);
    }

    public static Result fail(String msg) {
        return new Result<>(msg);
    }

    public static Result fail(Object data) {
        return new Result<>(data);
    }


    public static Result fail(Throwable e) {
        return new Result<>(e);
    }

}


