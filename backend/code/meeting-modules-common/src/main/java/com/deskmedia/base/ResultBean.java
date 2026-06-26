package com.deskmedia.base;

import com.deskmedia.enumer.other.ReturnEnum;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;

/**
 * 返回结果
 * @param
 */
@Slf4j
public class ResultBean implements Serializable {


    /** 成功 */
    public static final int SUCCESS = ConstKit.SUCCESS;
    /** 失败*/
    public static final int FAIL = ConstKit.FAIL;

    private static final long serialVersionUID = 1L;

    private int code = SUCCESS;
    private String msg = "success";
    private Object data;
    //授权码
    private String authCode = "";

    public ResultBean() {
    }

    public static ResultBean in(){
        return new ResultBean();
    }

    public ResultBean ok(){
        return this;
    }
    public ResultBean fail(){
        this.code = FAIL;
        this.msg = "fail";
        return this;
    }

    public ResultBean fail(String massage){
        this.code = FAIL;
        this.msg = massage;
        return this;
    }

    public ResultBean(Object data) {
        super();
        this.data = data;
    }

    public ResultBean(Throwable e) {
        super();
        this.msg = e.getMessage();
        this.code = FAIL;
    }

    public ResultBean(int code, String msg, Object data) {
        super();
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public ResultBean(int code, String msg, Object data, String authCode) {
        this.code = code;
        this.msg = msg;
        this.data = data;
        this.authCode = authCode;
    }

    /**
     * 没有登入
     *
     * @param object
     * @return
     * @Description:
     */
    public static ResultBean notLogin(Object object) {
        return new ResultBean(ReturnEnum.NOT_LOGIN.getCode(), ReturnEnum.NOT_LOGIN.getMsg(), object);
    }

    public int getCode() {
        return code;
    }

    public ResultBean setCode(int code) {
        this.code = code;
        return this;
    }

    public String getMsg() {
        return msg;
    }

    public ResultBean setMsg(String msg) {
        this.msg = msg;
        return this;
    }


    public Object getData() {
        return data;
    }

    public ResultBean setData(Object data) {
        this.data = data;
        return this;
    }

    public String getAuthCode() {
        return authCode;
    }

    public ResultBean setAuthCode(String authCode) {
        this.authCode = authCode;
        return this;
    }
}


