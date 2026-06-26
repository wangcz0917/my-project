package com.deskmedia.vo;

import org.springframework.stereotype.Component;

/**
 * @author Jun@i.js.cn -> 2018/8/12 12:23
 */
@Component
public class SysConst {

    /** 格式 后端用户seesion标识 */
    public static final String FORMAT_SESSION_ADMIN_USER= "ADMINUSER_%s";
    /** 格式 微信用户seesion标识 */
    public static final String FORMAT_SESSION_WEIXIN_USER = "WEIXINUSER_%s";
    /** 格式 钉钉用户seesion标识 */
    public static final String FORMAT_SESSION_DINGDING_USER = "DINGDINGUSER_%s";
    /** 格式 设备用户seesion标识 */
    public static final String FORMAT_SESSION_DEVICE_USER = "DEVICEUSER_%s";
    /** 格式 API用户seesion标识 */
    public static final String FORMAT_SESSION_API_USER = "APIUSER_%s";
    /** 设备seesion标识 */
    public static final String ROOM_NODE_SESSION="ROOMNODE";
    /** 人脸信息标识*/
    public static final String FACE_INFO = "AFCEINFO";
    /** 修改手机号发送短信验证码标识 */
    public static final String FORMAT_MODIFY_PHONE_VERIFY_CODE="MPVC_%s";
    /** 修改邮箱号发送邮箱验证码标识 */
    public static final String FORMAT_MODIFY_EMAIL_VERIFY_CODE="MEVC_%s";
    /** 用户登录发送短信验证码标识 */
    public static final String FORMAT_USER_LOGIN_VERIFY_CODE="ULVC_%s";
    /** 参数配置前置PNO标识 */
    public static final String PARA_CONFIG_ITEM_VALUE="PARACONFIG_%s";
    /** 跳转微信小程序预约URL */
    public static final String TO_WX_APPLET_ORDER_URL="http://hg.deskmediaapp.com/wxApplet/toOrder?boardroomId=%s";
    /** 跳转微信小程序登录的URL */
    public static final String TO_WX_APPLET_LOGIN_URL ="http://hg.deskmediaapp.com/wxApplet/OtherLogin?mac=%s";
    /** 二维码保存地址 */
    public static final String QR_CODE_FILE_PATH="/qr_code/";
    /** api推送地址 */
    public static final String API_PUSH_URL="/system/info/receive";

    /** 保密会议会议*/
    public static final String DEFAULT_MEEINTING_NAME = "保密会议";
    /** 允许=1 */
    public static final Integer ALLOW = 1;

    /** 不允许=0 */
    public static final Integer NOT_ALLOW = 0;

    /** 禁止=4 */
    public static final Integer BAN = 4;

    /** 删除状态=1 */
    public static final Integer HAS_IS_DEL = 1;

    /** 未删除状态=0 */
    public static final Integer NO_IS_DEL = 0;


    /** 启用=1 */
    public static final Integer ENABLE =1;

    /** 禁用=0 */
    public static final Integer DISABLE =0;

    /** 是=1 */
    public static final Integer YES=1;

    /** 否=0 */
    public static final Integer NO=0;

    /** 选中=1 */
    public static final Integer SELECTD = 1;

    /** 未选中=0 */
    public static final Integer NO_SELECT = 0;

    /** 有效*/
    public static final Integer VALID = 1;

    /** 部门根节点*/
    public static final Integer DEPT_ROOT_DEFAULT = 0;

    /**
     * 首页我审核的会议标识
     */
    public static final Integer HOME_PAGE_AUDIT = 1;
    /**
     * 首页我的会务标识
     */
    public static final Integer HOME_PAGE_LIVERY = 2;
    /**
     * 首页我出席的会议标识
     */
    public static final Integer HOME_PAGE_ATTENDE = 3;
    /**
     * 取消会议标识
     */
    public static final Integer CANCEL_MEETING_ATTENDE = 10;
    /**
     * 提前会议标识
     */
    public static final Integer ADVANCE_MEETING_ATTENDE = 11;
    /**
     * 延迟会议标识
     */
    public static final Integer DELAY_MEETING_ATTENDE = 12;
    /**
     * 催促会议标识
     */
    public static final Integer URGE_MEETING_ATTENDE = 13;

    /**
     * 人脸识别缓存标识
     */
    public static final String FACE_CACHE_ID = "FACE_CACHE_ID";

    public static final String ADMIN_USERS = "admin,hwadmin";

}
