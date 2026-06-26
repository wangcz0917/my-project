package com.deskmedia.enumer.qywechat;
/**
 * 扫码进入公众号场景
 * @author: zhangs
 * @date: 2019/6/26 19:09
 **/
public enum QYwechatEnum {

    /*//企业ID wwb8bbc9eb49956bdd // ww5b35c59679f0f843
    CORPID("ww5b35c59679f0f843", "企业ID"),
    //应用ID 2UnmedncFiDmQSNI4bUd_aAc5AQo-CvJ081E6malH3E // uEJtwxq9Rkf7FkHd_TaG7oQ_3piJp-oP4AtzSscL6Zk
    CORPSECRET("2UnmedncFiDmQSNI4bUd_aAc5AQo-CvJ081E6malH3E","应用ID"),
    EVENTTOKEN("EQTEKCfuvY","企业微信后台->管理工具->通讯录同步->设置接收事件服务器->Token（组织架构修改回调事件）"),
    EVENTENCODINGAESKEY("YYsNyiDBIY4HfMHNkrxkg6WjOBXN4xPOxT1vopMsIZ5","企业微信后台->管理工具->通讯录同步->设置接收事件服务器->EncodingAESKey（组织架构修改回调事件）"),*/

    ERRORCODE0("0","错误码：0，代表请求成功"),
    ERRORCODE42001("42001","错误码：42001，代表AccessToken过期，7200秒"),

    /*REQUIR("https://qyapi.weixin.qq.com/cgi-bin/","请求路径"),
    Token("gettoken","获取AccessToken接口"),
    DEPARTMENTLIST("department/list","获取部门列表接口"),
    USERLIST("user/list","获取部门人员列表接口"),*/

    TOKEN("qytoken","缓存名：qytoken"),
    USERCACHE("qyuser","缓存名：qyuser"),
    DEPARTMENTCACHE("qydepartment","缓存名：qydepartment");

    QYwechatEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }

    private final String code;
    private final String message;

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
