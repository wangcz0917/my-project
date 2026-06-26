package com.deskmedia.utils;

import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.http.HttpStatus;

import java.io.Serializable;


/**
 * 响应信息主体
 *
 * @author Jun
 */
@Data
@Accessors(chain = true)
public class Result implements Serializable {

    private static final long serialVersionUID = 1L;

    private int code = 200;
    private String msg;
    private Object data;

    public static Result ok() {
        Result result = new Result();
        result.setMsg("操作成功");
        return result;
    }

    public static Result ok(Object data) {
        Result result = new Result();
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    public static Result error() {
        return error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "未知异常，请联系管理员");
    }

    public static Result error(String msg) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR.value(), msg);
    }

    public static Result error(int code, String msg) {
        Result result = new Result();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }
}
