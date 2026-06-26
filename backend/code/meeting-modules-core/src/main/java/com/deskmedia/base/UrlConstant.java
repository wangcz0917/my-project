package com.deskmedia.base;

/**
 * top地址相关配置
 *
 * @author openapi@dingtalk
 * @date 2020/2/4
 */
public class UrlConstant {
    private static final String HOST = "https://oapi.dingtalk.com";

    /**
     * 钉钉网关 gettoken 地址
     */
    public static final String URL_GET_TOKEN = HOST + "/gettoken";

    /**
     * 获取 jsapi_ticket 地址
     */
    public static final String URL_GET_JSTICKET = HOST + "/get_jsapi_ticket";

    /**
     * 获取用户在企业内 userId 的接口URL
     */
    public static final String URL_GET_USER_INFO = HOST + "/user/getuserinfo";

    /**
     * 获取用户姓名的接口URL
     */
    public static final String URL_USER_GET = HOST + "/user/get";

    /**
     * 获取用户详情接口
     */
    public static final String URL_USER_V2_INFO = HOST + "/topapi/v2/user/get";

    /**
     * 获取部门列表接口URL
     */
    public static final String URL_DEPARTMENT_LIST = HOST + "/department/list";

    /**
     * 获取部门用户接口URL
     */
    public static final String URL_USER_SIMPLELIST = HOST + "/user/simplelist";

    /**
     * 获取部门所有用户
     */
    public static final String URL_USER_GETDEPTMEMBER=HOST + "/user/getDeptMember";

    /**
     * 删除企业回调接口url
     */
    public static final String DELETE_CALLBACK = "https://oapi.dingtalk.com/call_back/delete_call_back";

    /**
     * 注册企业回调接口url
     */
    public static final String REGISTER_CALLBACK = "https://oapi.dingtalk.com/call_back/register_call_back";

    /**
     * 获取部门详情2.0
     */
    public static final String URL_DEPARTMENT_GET_V2 = HOST + "/topapi/v2/department/get";

    /**
     * 获取部门详情
     */
    public static final String URL_DEPARTMENT_GET = HOST + "/department/get";

    /**
     * 获取部门详情
     */
    public static final String URL_USER_INFO = HOST + "/user/getuserinfo";


    /**
     * 创建审批实例
     */
    public static final String URL_PROCESS_INSTANCE_CREATE = HOST + "/topapi/processinstance/create";

    /**
     * 撤销流程审批
     */
    public static final String URL_PROCESS_INSTANCE_TERMINATE = HOST + "/topapi/process/instance/terminate";

    /**
     * 查询审批实例
     */
    public static final String URL_PROCESS_INSTANCE_GET = HOST + "/topapi/processinstance/get";

    /**
     * 获取审批钉盘空间信息接口
     */
    public static final String URL_PROCESS_INSTANCE_CSPACE_INFO = HOST + "/topapi/processinstance/cspace/info";


    /**
     * 上传文件到用户盯盘
     */
    public static final String URL_CSPACE_ADD = HOST + "/cspace/add";


    /**
     * 文件分块上传-开启/提交上传事务
     */
    public static final String URL_FILE_UPLOAD_TRANSACTION = HOST + "/file/upload/transaction";

    /**
     * 文件分块上传-上传文件块
     */
    public static final String URL_FILE_UPLOAD_CHUNK = HOST + "/file/upload/chunk";


    /**
     * 发送文件给用户
     */
    public static final String URL_ADD_TO_SINGLE_CHAT = HOST + "/cspace/add_to_single_chat";

    /**
     * 单步上传
     */
    public static final String URL_FILE_UPLOAD_SINGLE = HOST + "/file/upload/single";


    /**
     * 发送工作通知消息
     */
    public static final String URL_MESSAGE_CORPCONVERSATION_ASYNCSEND_V2 = HOST + "/topapi/message/corpconversation/asyncsend_v2";

    /**
     * 创建钉钉日程
     */
    public static final String CREATE_DINGING_SCHEDULE = "https://oapi.dingtalk.com/topapi/calendar/v2/event/create";

    /**
     * 取消钉钉日程
     */
    public static final String CANCEL_DINGING_SCHEDULE = "https://oapi.dingtalk.com/topapi/calendar/v2/event/cancel";


    /**
     * 发送普通消息
     */
    public static final String URL_MESSAGE_SEND_TO_CONVERSATION = HOST + "/message/send_to_conversation";

    /**
     * 创建钉钉群
     */
    public static final String URL_CREATE_CHAT = HOST + "/chat/create";
    /**
     * 获取群回话信息
     */
    public static final String URL_GET_CHAT_INFO = HOST + "/chat/get";
}
