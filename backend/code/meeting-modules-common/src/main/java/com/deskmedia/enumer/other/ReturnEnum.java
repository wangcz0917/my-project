package com.deskmedia.enumer.other;

/**返回结果集enum
 * @author CJ -> 2018/8/3 16:57
 */
public enum ReturnEnum {
    /** 成功 */
    SUCCESS(100,"SUCCESS"),
    /** 失败 */
    FAIL(101,"FAIL"),
    /** 超时 */
    TIME_OUT(102,"Sys Error"),
    /** 错误 */
    ERROR(103,"Sys Error"),
    /** 没有登入 */
    NOT_LOGIN(104,"not Login"),
    /** 没有权限 */
    NOT_PERMISSION(105,"not Permission"),
    /** 设备未授权 */
    DEVICE_UNAUTHORIZED(201,"device Unauthorized"),
    /** 设备未绑定 */
    DEVICE_UNBOUND(202,"device Unbound"),
    /** 设备未允许 */
    DEVICE_ALLOW(203,"device allow"),
    /** 设备已禁用 */
    DEVICE_DISABLE(205,"device disable"),
    /** 微信未绑定 */
    WEIXIN_UNBOUND(301,"device Unbound"),
    /** 钉钉未绑定 */
    DINGDING_UNBOUND(401,"device Unbound"),
    /** 企业未开通应用 */
    DINGDING_NO_APPLICATION(501,"企业未开通应用"),
    /** 账号为空*/
    ACCOUNT_IS_EMPTY(1001,"请输入账号"),
    /** 密码为空*/
    PASSWORD_IS_EMPTY(1002,"请输入密码"),
    /** 账户不存在*/
    USER_NO_EXIST(1003,"账户不存在"),
    /** 密码错误*/
    PASSWORD_ERROR(1004,"密码错误");


    ReturnEnum(Integer code, String msg){
        this.code = code;
        this.msg = msg;
    }

    private final Integer code;
    private final String msg;

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

}
