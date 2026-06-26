package com.deskmedia.dingding;

public class DingUrlConstant {
    private static final String HOST = "https://oapi.dingtalk.com";

    /**
     * 钉钉网关 gettoken 地址
     */
    public static final String URL_GET_TOKEN = HOST + "/gettoken";

    /**
     * 获取部门列表接口URL
     */
    public static final String URL_DEPARTMENT_LIST = HOST + "/department/list";

    /**
     * 获取部门详情接口URL
     */
    public static final String URL_DEPARTMENT_DETAIL = HOST + "/topapi/v2/department/get";

    /**
     * 获取部门用户接口URL
     */
    public static final String URL_USER_SIMPLELIST = HOST + "/user/simplelist";



    /**
     * 获取部门用户详细信息接口URL
     */
    public static final String URL_USER_DETAIL_SIMPLELIST = HOST + "/topapi/v2/user/list";

    /**
     * 获取用户姓名的接口URL
     */
    public static final String URL_USER_GET = HOST + "/user/get";

    /**
     * 获取用户详情
     */
    public static final String URL_USER_INFO = HOST + "/user/getuserinfo";

    /**
     * 获取用户基本信息详情
     */
    public static final String URL_USER_BASE_INFO = HOST + "/sns/getuserinfo_bycode";


    /**
     * 获取 jsapi_ticket 地址
     */
    public static final String URL_GET_JSTICKET = HOST + "/get_jsapi_ticket";
}
