package com.deskmedia.base;


import com.deskmedia.utils.MD5Utils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Description: 常量工具
 *
 * @Author:chenjiacheng
 * @Date: 2018/5/9 12:53
 */
public class ConstKit {

    /**
     * 版本号
     * 修改此变量时，必须同步修改readme.md中的版本号
     */
    public static final String version = "v20.1.4.2";

    /**
     * 默认接口参数到参数名名映射
     */
    public static Map<String, String> ApiParamExplainMap;

    /**
     * 公钥别名
     */
    public static final String LICENSE_PUBLIC_ALIAS = "publicCert";
    /**
     * 公钥密码
     */
    public static final String LICENSE_STORE_PASS = "public_deskmedia_88846606";

    /**
     * oa userCode登录后台密钥
     */
    public static final String HUIGUAN_OA_LOGIN_KEY = "P0M8J+KWNxwTBm4G4RAhEg==";

    /**
     * 请求头-授权码参数名
     */
    public static final String HEADER_AUTH_CODE = "Auth_code";

    /**x-origin
     * 请求头-自定义源
     */
    public static final String HEADER_X_ORIGINS = "x-Origins";

    /**
     * 请求头-租户id
     */
    public static final String HEADER_TENANT = "X-Tenant";


    /**
     * 持票人
     */
    public static final String BEARER = "Bearer ";

    /**
     * 前端过来的静态路径url
     */
    public static final String AUTH_URL = "auth_url";

    /**
     * RefreshToken,用于自动刷新token
     */
    public static final String REFRESH_CODE = "refresh_code";

    /**
     * JWT过期时间，一个小时
     */
    public static final Long JWT_EXPIRATION = 60 * 60L;

    /**
     * 授权码-数据缓存名
     */
    public static final String EHCACHE_AUTH_NAME = "authCache";

    /**
     * 验证码-数据缓存名
     */
    public static final String EHCACHE_VERIFY_CODE = "verifyCode";

    /**
     * 授权码-数据缓存名
     */
    public static final String EHCACHE_SAVE_FILE = "saveFile";

    /**
     * 当前租户-数据缓存名
     */
    public static final String TENANT_CACHE = "tenantCache";

    /**
     * 请求其他状态码
     */
    public static final int OTHER = -1;

    /**
     * 请求成功状态码
     */
    public static final int SUCCESS = 0;

    /**
     * 请求失败状态码
     */
    public static final int FAIL = 1;

    public static final int FORBIDDEN = 403;

    /**
     * 请求成功信息
     */
    public static final String SUCCESS_MSG = "success";
    /**
     * 请求失败信息
     */
    public static final String FAIL_MSG = "fail";

    /**
     * 请求没有权限状态码
     */
    public static final int NOT_PERMISSIONS = 2;

    /**
     * 请求未登录状态码
     */
    public static final int NOT_LOGIN = 3;

    /**
     * 激活码异常 状态码
     */
    public static final int LICENSE_ERROR_CODE = 4;

    /**
     * 微信重新授权
     */
    public static final int AGAIN_AUTH = 1001;

    /**
     * 默认时间格式
     */
    public static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd HH:mm";

    /**
     * 默认时间格式
     */
    public static final String DEFAULT_DATE_FORMAT_CHINESE = "yyyy年MM月dd日 HH:mm";


    /**
     * 时间格式 天
     */
    public static final String DEFAULT_DATE_DAY_FORMAT = "yyyy-MM-dd";


    /**
     * 时间格式 秒
     */
    public static final String DEFAULT_DATE_SECOND_FORMAT = "yyyy-MM-dd HH:mm:ss";
    /**
     * 时间文件格式
     */
    public static final String DEFAULT_DATE_SECOND_FORMAT_FILE = "yyyy年MM月dd日HH时mm分ss秒";

    /**
     * 默认排序值
     */
    public static final int DEFAULT_SORT = 99;

    /**
     * 默认网转串端口号
     */
    public static final int DEFAULT_SERIAL_PORT = 10006;

    /**
     * 会务角色标识
     */
    public static final String MEETING_ADMIN_ROLE_CODE = "meeting_admin";

    /**
     * 使用主持人控制功能标志
     */
    public static final String ADMINMENU_FLAG = "P_AdminMenu_Use";

    /**
     * 使用会务人员控制功能标志
     */
    public static final String CONFERENCE_COORDINATOR = "M_Conference_Coordinator";

    /**
     * 使用借阅管理人员控制功能标志
     */
    public static final String BORROWING_COORDINATOR = "M_Borrowing_Coordinator";

    /**
     * 使用会议秘书控制功能标志
     */
    public static final String CONFERENCE_SECRETARY = "M_Conference_Secretary";

    /**
     * 使用普通人员控制功能标志
     */
    public static final String COMMON_USER = "M_Common_User";

    /**
     * 使用简报员功能标志
     */
    public static final String BULLETIN_FLAG = "M_Bulletin_Briefing";


    /**
     * 使用部门会议室管理控制功能标志
     */
    public static final String DEPT_ADMIN = "M_DEPT_ADMIN";


    /**
     * 用户默认头像
     */
    public static final String DEFAULT_USER_FACE = "/UploadFile/Avatar/avatar.jpg";

    /**
     * 用户头像格式
     */
    public static final String USER_FACE_FORMAT = "png";

    /**
     * 中控默认布局图
     */
    public static final HashMap DEFAULT_LAYOUTBG = new HashMap() {
        {
            put("src", "/UploadFile/NodeLayout/Background/default.png");
            put("height", "325");
            put("width", "1078");
        }
    };

    /**
     * 默认会议室编号
     */
    public static final String DEFAULT_ROOMNO = "DEFAULT";

    /**
     * 缓存会议信息KEY
     */
    public static final String DEFAULT_TMEETING = "defaulMeeting";

    /**
     * 数字默认类型-1
     */
    public static final int DEFAULT_UNDER_ONE = -1;

    /**
     * 数字默认类型0
     */
    public static final int DEFAULT_TYPE_ZERO = 0;
    /**
     * 数字默认类型1
     */
    public static final int DEFAULT_TYPE_ONE = 1;
    /**
     * 数字默认类型2
     */
    public static final int DEFAULT_TYPE_TWO = 2;
    /**
     * 数字默认类型3
     */
    public static final int DEFAULT_TYPE_THREE = 3;
    /**
     * 数字默认类型4
     */
    public static final int DEFAULT_TYPE_FOUR = 4;
    /**
     * 数字默认类型5
     */
    public static final int DEFAULT_TYPE_FIVE = 5;
    /**
     * 数字默认类型6
     */
    public static final int DEFAULT_TYPE_SIX = 6;
    /**
     * 数字默认类型7
     */
    public static final int DEFAULT_TYPE_SEVEN = 7;
    /**
     * 数字默认类型8
     */
    public static final int DEFAULT_TYPE_EIGHT = 8;
    /**
     * 数字默认类型9
     */
    public static final int DEFAULT_TYPE_NINE = 9;
    /**
     * 数字默认类型10
     */
    public static final int DEFAULT_TYPE_TEN = 10;

    /**
     * 默认Integer类型0
     */
    public static final Integer DEFAULT_INTEGER_TYPE_ZERO = 0;
    /**
     * 默认Integer类型1
     */
    public static final Integer DEFAULT_INTEGER_TYPE_ONE = 1;
    /**
     * 默认Integer类型2
     */
    public static final Integer DEFAULT_INTEGER_TYPE_TWO = 2;
    /**
     * 默认Integer类型3
     */
    public static final Integer DEFAULT_INTEGER_TYPE_THREE = 3;
    /**
     * 默认Integer类型4
     */
    public static final Integer DEFAULT_INTEGER_TYPE_FOUR = 4;
    /**
     * 默认Integer类型5
     */
    public static final Integer DEFAULT_INTEGER_TYPE_FIVE = 5;
    /**
     * 默认Integer类型6
     */
    public static final Integer DEFAULT_INTEGER_TYPE_SIX = 6;
    /**
     * 默认Integer类型7
     */
    public static final Integer DEFAULT_INTEGER_TYPE_SEVEN = 7;
    /**
     * 默认Integer类型8
     */
    public static final Integer DEFAULT_INTEGER_TYPE_EIGHT = 8;
    /**
     * 默认Integer类型9
     */
    public static final Integer DEFAULT_INTEGER_TYPE_NINE = 9;
    /**
     * 默认Integer类型10
     */
    public static final Integer DEFAULT_INTEGER_TYPE_TEN = 10;


    /**
     * 默认字符串布尔类型true
     */
    public static final String DEFAULT_BOOLEAN_TYPE_TRUE = "true";
    /**
     * 默认字符串布尔类型false
     */
    public static final String DEFAULT_BOOLEAN_TYPE_FALSE = "false";

    /**
     * 系统最小单位 （会议/议题）
     */
    public static final String LEASTUNIT = "Meeting";

    /**
     * 系统最小单位参数编号
     */
    public static final String LEAST_UNIT_NO = "MeetingUnit";

    /**
     * 多会议室会议配置单位
     */
    public static final String MULTIPLE_ROOM_MEETING_UNIT = "Single";

    /**
     * 会议签到模板文件名
     */
    public static final String MEETING_SIGN_TEMPLATE = "meetingSignTemplate.ftl";

    /**
     * 会议投票模板文件名
     */
    public static final String MEETING_VOTE_TEMPLATE = "meetingVoteTemplate.ftl";


    /**
     * 切图完成回调地址
     */
    public static final String SLICING_CALLBACK_URL = "{0}/slicing/slicingCallback";
    /**
     * 切图进度地址
     */
    public static final String SLICING_PROGRESS_URL = "{0}/slicing/slicingProgress";
    /**
     * 转换完成回调地址
     */
    public static final String PPT2HTML_CALLBACK_URL = "{0}/ppt2htmlback/ppt2htmlCallback";

    /**
     * 字体变更接口
     */
    public static final String SLICING_FONT_CHANGE_URL = "/config/fontChange";

    /**
     * 文件切图接口
     */
    public static final String SLICING_URL = "/slicing";


    /**
     * 主题参数
     */
    public static final String THEME_NO = "themeType";

    /**
     * 名称
     */
    public static final String name = "name";

    /**
     * 值
     */
    public static final String value = "value";

    /**
     * rtmp推流配置是否打开字段
     */
    public static final String isOpen = "isOpen";

    /**
     * rtmp推流配置地址字段
     */
    public static final String url = "url";

    /**
     * OPTIONS请求类型
     */
    public static final String OPTIONS = "OPTIONS";

    /**
     * 批注插图标记
     */
    public static final String POSTIL_MARK = "postil";


    /**
     * 终端最大数量KEY
     */
    public static final String NODE_NUMBER_KEY = "nodeNumber";


    /**
     * 终端最大数量加密密匙
     */
    public static final String NODE_NUMBER_ENCRYPT_KEY = "DeskMedia";


    /**
     * 客户端第一屏背景图
     */
    public static final String REAR_SCREEN_BG = "rearScreenBg";

    /**
     * 中控升降按钮控制
     */
    public static final String RISE_AND_DROP = "RiseAndDropButton";


    /**
     * 来宾名称
     */
    public static final String GUEST_NAME = "guestName";


    /**
     * 安卓大屏
     */
    public static final String ANDROID_BIGSCREEN = "android_bigscreen";


    /**
     * pad主题
     */
    public static final String PAD_THEME = "pad_theme";

    /**
     * 大屏主题
     */
    public static final String SCREEN_THEME = "screen_theme";


    /**
     * 鸿蒙客户端设置,权限json
     */
    public static final String HEM_SETTING_FLAG = "hemSettingFlag";

    /**
     * 荣耀客户端设置,权限json
     */
    public static final String HON_SETTING_FLAG = "honSettingFlag";


    /**
     * 联想客户端设置,权限json
     */
    public static final String LEN_SETTING_FLAG = "lenSettingFlag";


    /***
     * JWT明文密匙
     */
    public static final String MD5_KEY = MD5Utils.md5("DeskMedia");


    /**
     * 桌牌服务器默认端口
     */
    public static int TABLE_PLATE_PORT = 8088;

    /**
     * linux桌牌默认端口
     */
    public static int LINUX_TABLE_PLATE_PORT = 8089;

    /**
     * 新款桌牌默认端口
     */
    public static int NEW_TABLE_PLATE_PORT = 8091;

    /**
     * 网络墨水屏默认端口
     */
    public static int NET_INK_TABLE_PLATE_PORT = 1883;


    /**
     * 普通桌牌Map键名称
     */
    public static final String NORMAL_TABLEPLATE_LIST_NAME = "normalTablePlateInfos";

    /**
     * 墨水屏Map键名称
     */
    public static final String INK_TABLEPLATE_LIST_NAME = "inkInfos";

    /**
     * 刷新wifi墨水屏桌牌正面的区分代码
     */
    public static final int positive = 161;
    /**
     * 刷新wifi墨水屏桌牌双面的区分代码
     */
    public static final int reverse = 162;
    /**
     * 刷新wifi墨水屏桌牌反面的区分代码
     */
    public static final int doubleSided = 163;


    /**
     * WiFI墨水屏请求WiFi刷图接口地址
     */
    public static final String WiFi_EInk_BrushImage_Interface = "/esls_new/associate/refreshScreenByImgdata";

    /**
     * WiFI墨水屏请求获取桌牌设备接口
     */
    public static final String WiFi_EInk_Device_Interface = "/esls_new/associate/getTagsMsg";

    /**
     * WiFI墨水屏请求调用第三方接口搜索基站
     */
    public static final String WiFi_EInk_BaseStation_Interface = "/esls_new/associate/getRoutersMsg";

    /**
     * WiFI墨水屏默认服务IP
     */
    public static final String WiFi_EInk_ServiceIp_Default = "http://127.0.0.1:8077";


    /**
     * linux桌牌Map键名称
     */
    public static final String LINUX_TABLEPLATE_LIST_NAME = "linuxTablePlateInfos";

    /**
     * 新款桌牌Map键名称
     */
    public static final String NEW_TABLEPLATE_LIST_NAME = "newTablePlateInfos";

    /**
     * 网络墨水屏Map键名称
     */
    public static final String NET_INK_TABLEPLATE_LIST_NAME = "netInkInfos";

    /**
     * 桌牌发送命令限制超时时间（秒）
     */
    public static final long TABLE_ERROR_TIME = 20;

    /**
     * 有线墨水屏发送命令限制超时时间（秒）
     */
    public static final long NET_TABLE_ERROR_TIME = 10;

    /**
     * 新款桌牌发送命令限制超时时间（秒）
     */
    public static final long NEW_TABLE_ERROR_TIME = 5;

    /**
     * 密级开启
     */
    public static final String ENCRYPT_LEVEL_ON = "1";
    /***
     * 是否开启文件加密
     */
    public static final Integer ENCODE_TYPE_ON = 1;
    /**
     * 密级开关
     */
    public static final String PREPARE_SWITCH = "prepareSwitch";

    /**
     * 密级开启
     */
    public static final String PREPARE_ON = "1";
    /**
     * 客户端第一屏默认图片
     */
    public static final String DEFAULT_IMAGE_NAME = "bg.jpg";

    /**
     * 大屏第一屏默认图片
     */
    public static final String DEFAULT_BIG_IMAGE_NAME = "bgbs.jpg";

    /**
     * 自定义主题
     */
    public static final String CUSTOM_THEME = "e";

    /**
     * 默认子网掩码
     */
    public static final String SUB_NET_MASK = "255.255.255.0";

    /**
     * com口监听配置
     */
    public static final String COM_PORT_CONFIG = "comPortConfig";

    /**
     * com配置开启
     */
    public static final String CONFIG_OPEN = "on";


    /**
     * 模板初始ID
     */
    public static final int LAYOUT_TEMP_START_NUM = 4121;

    /**
     * linux桌牌无人员终端标识
     */
    public static final String NO_IMG_URL = "nonePeople";


    /**
     * padv16==>自定义logo开关
     */
    public static final String LOGO_CONFIG_SWITCH = "logoConfigSwitch";

    /**
     * padv16==>公司logo
     */
    public static final String PAD_LOGO = "padLogo";


    /**
     * 国网==>二次密码认证
     */
    public static final String SECONDARY_VALIDATION = "secondaryValidation";

    /**
     * 远程信号配置
     */
    public static final String REMOTE_SIGNAL_SWITCH = "remoteSignalSwitch";

    /**
     * padv16 ==>账号登录密码界面logo 门户logo
     */
    public static final String PAD_PORTAL_LOGO = "padPortalLogo";


    /**
     * 自动进入系统
     */
    public static final String AUTO_LOGIN = "autoLogin";


    /**
     * 钉钉消息推送url
     */
    public static final String DING_PUSH_URL = "DING_PUSH_URL";


    /**
     * 电子邮件发送模板
     */
    public static final String EMAIL_SEND_TEMPLATE = "emailTemplates.ftl";


    /**
     * 验证码长度
     */
    public static final int VERIFY_CODE_SIZE = 6;

    /**
     * 是否切高像素图片
     */
    public static final String IMAGE_CUT = "imageCut";


    /**
     * 投屏配置
     */
    public static final String PROJECTION_SCREEN = "projectionScreen";


    /**
     * iot按键板标识名称
     */
    public static final String IOT_KEY_BOARD = "iotKeyBoard";


    public static final String[] SOURCE_FILE_WORD_SUFFIX = {"docx", "wps"};

    /***
     * 人员默认序号
     */
    public static final String USER_SORT = "999999999999";

    /***
     * 自动开会会议标识
     */
    public static final String AUTOMEETING = "自动开关";

    /**
     * 门牌默认开启时间
     */
    public static final String START_REGULARLY = "08:00";

    /**
     * 门牌默认关闭时间
     */
    public static final String STOP_REGULARLY = "22:00";


    /**
     * 会议预约手机端-签到页面地址
     */
    public static final String MEETING_SIGN_URL = "?url=/pages/meetingSign/meetingSign&meetingId={0}&tenantId={1}&corpId={2}";

    /**
     * 会议预约手机端-会议预约地址
     */
    public static final String MEETING_RESERVATION_URL = "?url=/pages/meetChanges/meetChanges&roomNo={0}&tenantId={1}&corpId={2}";

    /**
     * 会议预约手机端-用户扫码登录
     */
    public static final String USER_SCAN_LOGIN_URL = "?url=&nodeId={0}&tenantId={1}&corpId={2}";

    /**
     * DWG文件后缀
     */
    public static final String DWG_SUFFIX = "dwg";

    /**
     * 微信相关配置信息
     */
    public enum WechatConfigEnum {

        //微信配置
        WX_PUBLIC_APP_ID("微信公众号AppId", "PublicAppId"),
        WX_PUBLIC_APP_TOKEN("微信公众号Token", "PublicAppToken"),
        WX_PUBLIC_APP_SECRET_KEY("微信公众号密钥secret", "PublicAppSecretKey"),
        WX_PUBLIC_APP_AES_KEY("微信公众号aeskey", "PublicEncodingAESKey"),

        //小程序配置
        WX_MINI_APP_ID("微信小程序AppId", "MiniAppId"),
        WX_MINI_APP_TOKEN("微信小程序Token", "MiniAppToken"),
        WX_MINI_APP_SECRET_KEY("微信小程序密钥secret", "MiniAppSecretKey"),
        WX_MINI_APP_AES_KEY("微信小程序aeskey", "MiniAppAesKey"),
        WX_MINI_APP_MSG_DATA_FORMAT("微信小程序msgdataformat", "MiniAppMsgDataFormat"),

        //微信模板配置
        WX_ORDER_MEETING_CODE("微信会议室预约通知模板ID", "WxOrderMeetingCode"),
        WX_MEETING_START_CODE("微信会议通知模板ID", "WxMeetingStartCode"),
        WX_MEETING_CANCEL_CODE("微信会议取消通知模板ID", "WxMeetingCancelCode"),
        WX_MEETING_CHANGE_CODE("微信会议变更通知模板ID", "WxMeetingChangeCode"),

        ;
        public String name, key;

        WechatConfigEnum(String name, String key) {
            this.name = name;
            this.key = key;
        }
    }

    /***
     * 阿里云相关配置
     */
    public enum AliyunConfigEnum {

        //短信配置
        ALIYUN_SMS_TEMPLATE_ID("阿里云短信服务模板Id", "AliyunSmsTemplateId"),
        ALIYUN_SMS_SIGN_NAME("阿里云短信服务签名", "AliyunSmsSignName"),
        ALIYUN_SMS_ACCESS_KEY_ID("阿里云短信服务accessKeyId", "AliyunSmsAccessKeyId"),
        ALIYUN_SMS_ACCESS_SECRET("阿里云短信服务accessSecret", "AliyunSmsAccessSecret"),
        ALIYUN_SMS_RESIDUAL_COUNT("阿里云短信服务可用条数", "AliyunSmsResidualCount"),

        //短信模板id
        ALIYUN_SMS_NAME("阿里云短信服务模板开头名称", "AliyunSmsSignName"),
        ALIYUN_SMS_MEETING_START_CODE("会议开始提醒模板CODE", "AliyunSmsMeetingStartCode"),
        ALIYUN_SMS_MEETING_LINK_CODE("会议开始提醒模板CODE带确认参会链接", "AliyunSmsMeetingLinkCode"),
        ALIYUN_SMS_MODIFY_PHONE_CODE("修改手机号模板CODE", "AliyunSmsModifyPhoneCode"),
        ALIYUN_SMS_USER_LOGIN_CODE("UserLogin", "AliyunSmsUserLoginCode"),
        ALIYUN_SMS_MEETING_CANCEL_CODE("取消会议模板CODE", "AliyunSmsMeetingCancelCode"),
        ALIYUN_SMS_MEETING_CHANGE_CODE("修改会议模板CODE", "AliyunSmsMeetingChangeCode"),
        ALIYUN_SMS_MEETING_AUDIT_CODE("会议审核通知CODE", "AliyunSmsMeetingAuditCode"),
        ALIYUN_SMS_MEETING_AUDITOK_CODE("会议审核通过通知CODE", "AliyunSmsMeetingAuditokCode"),
        ALIYUN_SMS_MEETING_AUDITFAIL_CODE("会议审核不通过通知CODE", "AliyunSmsMeetingAuditfailCode"),

        //语音配置
        ALIYUN_CALL_TEMPLATE_ID("阿里云语音服务模板Id", "AliyunCallTemplateId"),
        ALIYUN_CALL_CALLED_SHOW_NUMBER("阿里云语音呼叫被显号码", "AliyunCallCalledShowNumber"),
        ALIYUN_CALL_ACCESS_KEY_ID("阿里云语音服务accessKeyId", "AliyunCallAccessKeyId"),
        ALIYUN_CALL_ACCESS_SECRET("阿里云语音服务accessSecret", "AliyunCallAccessSecret"),
        ALIYUN_CALL_PLAY_NUMBER("语音通知播放次数", "AliyunCallPlayNumber"),

        ;
        public String name, key;

        AliyunConfigEnum(String name, String key) {
            this.name = name;
            this.key = key;
        }

    }

    /***
     * 企业微信相关配置
     */
    public enum QywechatConfigEnum {

        //基础配置
        QYWECHAT_BASE_DEPARTMENT_NAME("企业名称（真实名称）", "DepartmentName"),
        QYWECHAT_BASE_CORP_ID("企业Id", "CorpId"),
        QYWECHAT_BASE_CORP_SECRET("应用ID：有权限访问的应用都可以", "CorpSecret"),
        //"企业微信后台->管理工具->通讯录同步->设置接收事件服务器->Token（租户架构修改回调事件）"
        QYWECHAT_BASE_EVENT_TOKEN("接收回调事件服务器Token", "EventToken"),
        //"企业微信后台->管理工具->通讯录同步->设置接收事件服务器->EncodingAESKey（租户架构修改回调事件）"
        QYWECHAT_BASE_EVENT_ENCODINGAESKEY("接收回调事件服务器EncodingAESKey", "EventEncodingAESKey"),

        //接口配置
        QYWECHAT_INTERFACE_REQUIR("接口请求路径：主路径", "Requir"),
        QYWECHAT_INTERFACE_TOKEN("获取AccessToken接口", "Token"),
        QYWECHAT_INTERFACE_DEPARTMENT_LIST("获取部门列表接口", "DepartmentList"),
        QYWECHAT_INTERFACE_USER_LIST("获取部门人员列表接口", "UserList"),
        QYWECHAT_INTERFACE_CONVERT_TO_OPENID("用户userid转openid", "ConvertToOpenid"),

        ;
        public String name, key;

        QywechatConfigEnum(String name, String key) {
            this.name = name;
            this.key = key;
        }

    }

    /***
     * 邮箱配置
     */
    public enum EmailConfigEnum {

        EMAIL_SMTP_EMAIL_SERVER_HOST("Smtp邮箱服务器host", "SmtpEmailServerHost"),
        EMAIL_SMTP_PROTOCOL("SmtpProtocol", "SmtpProtocol"),
        EMAIL_SMTP_USER_NAME("邮箱服务器userName/发件人账号", "SmtpUserName"),
        EMAIL_SMTP_PASSWORD("邮箱服务器password/发件人密码", "SmtpPassword"),
        EMAIL_SMTP_PORT("邮箱服务器端口", "SmtpPort"),

        ;
        public String name, key;

        EmailConfigEnum(String name, String key) {
            this.name = name;
            this.key = key;
        }


    }

    /***
     * 会议记录模板文件
     */
    public static final String SUMMARY_NAME = "meetingTemplate.ftl";


    /***
     * 简报模板文件
     */
    public static final String BULLETIN_NAME = "bulletinTemplate.ftl";

    /***
     * 简报模板文件后缀
     */
    public static final String BULLETIN_NAME_SUFFIX = ".doc";

    /***
     * 超级管理员标识
     * 不准用这个判断是否是超级管理员，一律根据UserType去判断
     */
    public static final String ADMIN_FLAG = "admin";

    /***
     * 超级管理员id标识
     * 不准用这个判断是否是超级管理员，一律根据UserType去判断
     */
    public static final Integer ADMIN_ID = 351;


    public enum DingConfigEnum {
        //钉钉配置
        DING_APPKEY("dingtalk.appKey", "ddAPPKEY"),
        DING_APPSECRET("dingtalk.appSecret", "ddAPPSECRET"),
        DING_AGENTID("dingtalk.agentId", "ddAGENTID"),
        DING_CORPID("dingtalk.corpId", "ddCORPID"),
        DING_AESKEY("dingtalk.aesKey", "ddAESKEY"),
        DING_TOKEN("dingtalk.token", "ddTOKEN"),

        DING_CREATE_ROOM_TYPE("钉钉创建会议室类型", "DING_CREATE_ROOM_TYPE"),
        DING_NAVIGATIONID("钉钉创建会议模板的id(需要从数据库找出tnavigation表中的PKID)", "DING_NAVIGATIONID"),
        DING_ISTOPICTYPE("创建模板时是否启用议题 1 启用0 不启用", "DING_ISTOPICTYPE"),
        DING_ENCODEFILETYPE("创建模板时文件是否加密1加密 0不加密", "DING_ENCODEFILETYPE"),
        DING_ISSECRETLEVELT("创建模板时文件是否加密(1加密0不加密)", "DING_ISSECRETLEVELT"),

        DING_ISSECRECY("创建会议时是否保密1保密 0不保密", "DING_ISSECRECY"),
        ;
        public String name, key;

        DingConfigEnum(String name, String key) {
            this.name = name;
            this.key = key;
        }

    }


    /**
     * 可立控别名白名单
     */
    public static final String KLK_WHITE_BORROW_NODE = "klkWhiteBorrowNode";

    /**
     * 会议室Wi-Fi管理配置值
     */
    public static final String ROOM_WIFI_MANAGE = "ROOM_WIFI_MANAGE";

    /**
     * 可立控配置值
     */
    public static final String IMMEDIATE_CONTROL = "IMMEDIATE_CONTROL";


    /***
     * 切图文件夹名称
     */
    public static final String SLICING_IMA_FOLDER = "OriginalFigure";

    /***
     * 用户批注图片文件夹名称
     */
    public static final String USER_COMMENT_IMA_FOLDER = "CommentImages";

    /**
     * 手机端配置
     */
    public static class MobilePlatform {


    }

    /**
     * 主持人角色编码
     */
    public static final String CHAIRPERSON = "chairperson";


    /**
     * 默认纪要模板
     */
    public enum DEFAULT_MEETING_MINUTES_TEMPLATE_DATA {

        DEFAULT_MEETING_MINUTES_TEMPLATE_DATA("默认模板", "<div id=\"formContainer\" style=\"font-size: 20px;line-height: 1.8;\">\r\n          <div style=\"color: #666;flex: 1;text-align:center;font-size: 1.15em;font-weight: bold;margin-bottom: 1.15em;font-family: 黑体;\"><span style=\"outline: none;\" data-name=\"meetingName\" contenteditable=\"true\">中共XX市人民检察院党组</span><span>会议纪要</span></div>\r\n          <div id=\"editableForm\">\r\n              <div style=\"display: flex;margin: 0 0 0.8em 0;\">\r\n                  <label style=\"width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;\">时间:</label>\r\n                  <span style=\"color: #666; flex: 1;outline: none;\" data-name=\"meetingTime\" contenteditable=\"true\"></span>\r\n              </div>\r\n              <div style=\"display: flex;margin: 0 0 0.8em 0;\">\r\n                  <label style=\"width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;\">地点:</label>\r\n                  <span style=\"color: #666; flex: 1;outline: none;\" data-name=\"address\" contenteditable=\"true\"></span>\r\n              </div>\r\n              <div style=\"display: flex;margin: 0 0 0.8em 0;\">\r\n                  <label style=\"width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;\">出席:</label>\r\n                  <span style=\"color: #666; flex: 1;outline: none;\" data-name=\"attend\" contenteditable=\"true\"></span>\r\n              </div>\r\n              <div style=\"display: flex;margin: 0 0 0.8em 0;\">\r\n                  <label style=\"width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;\">缺席:</label>\r\n                  <span style=\"color: #666; flex: 1;outline: none;\" data-name=\"absent\" contenteditable=\"true\"></span>\r\n              </div>\r\n              <div style=\"display: flex;margin: 0 0 0.8em 0;\">\r\n                  <label style=\"width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;\">列席:</label>\r\n                  <span style=\"color: #666; flex: 1;outline: none;\" data-name=\"presence\" contenteditable=\"true\"></span>\r\n              </div>\r\n              <div style=\"display: flex;margin: 0 0 0.8em 0;\">\r\n                  <label style=\"width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;\">记录:</label>\r\n                  <span style=\"color: #666; flex: 1;outline: none;\" data-name=\"recorder\" contenteditable=\"true\"></span>\r\n              </div>\r\n          </div>\r\n      </div>\r\n        <div id=\"editorContainer\" style=\"font-size: 18px;line-height: 1.8;\" class=\"text\"></div>", "/UploadFile/MinutesTemplate/default.png"),
        RED_MEETING_MINUTES_TEMPLATE_DATA("红头模板", "<div id=\"formContainer\" style=\"font-size: 18px;line-height: 1.8;\">\n" +
                "          <div data-name=\"meetingName\" contenteditable=\"true\" style=\"width: 100%;margin-bottom:1em;font-size:2em;font-family: ;text-align: center;\" 方正小标宋简体\";text-align:center;letter-spacing:0.8em;color:red;\"=\"\">中共XX市人民检察院党组</div>\n" +
                "          <div style=\"width: 100%;margin-bottom:1.67em;font-size:2em;font-family: ;text-align: center;\" 方正小标宋简体\";text-align:center;letter-spacing:0.8em;color:red;\"=\"\">会议纪要</div>\n" +
                "          <div style=\"width:100%;height:3px;line-height: normal;background:red;\"></div>\n" +
                "          <div id=\"editableForm\" style=\"margin-top:1.1em;\">\n" +
                "              <div style=\"display: flex;margin: 0 0 0.8em 0;\">\n" +
                "                  <label style=\"width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;\">时间:</label>\n" +
                "                  <span style=\"color: #666; flex: 1;outline: none;\" data-name=\"meetingTime\" contenteditable=\"true\"></span>\n" +
                "              </div>\n" +
                "              <div style=\"display: flex;margin: 0 0 0.8em 0;\">\n" +
                "                  <label style=\"width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;\">地点:</label>\n" +
                "                  <span style=\"color: #666; flex: 1;outline: none;\" data-name=\"address\" contenteditable=\"true\"></span>\n" +
                "              </div>\n" +
                "              <div style=\"display: flex;margin: 0 0 0.8em 0;\">\n" +
                "                  <label style=\"width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;\">出席:</label>\n" +
                "                  <span style=\"color: #666; flex: 1;outline: none;\" data-name=\"attend\" contenteditable=\"true\"></span>\n" +
                "              </div>\n" +
                "              <div style=\"display: flex;margin: 0 0 0.8em 0;\">\n" +
                "                  <label style=\"width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;\">缺席:</label>\n" +
                "                  <span style=\"color: #666; flex: 1;outline: none;\" data-name=\"absent\" contenteditable=\"true\"></span>\n" +
                "              </div>\n" +
                "              <div style=\"display: flex;margin: 0 0 0.8em 0;\">\n" +
                "                  <label style=\"width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;\">列席:</label>\n" +
                "                  <span style=\"color: #666; flex: 1;outline: none;\" data-name=\"presence\" contenteditable=\"true\"></span>\n" +
                "              </div>\n" +
                "              <div style=\"display: flex;margin: 0 0 0.8em 0;\">\n" +
                "                  <label style=\"width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;\">记录:</label>\n" +
                "                  <span style=\"color: #666; flex: 1;outline: none;\" data-name=\"recorder\" contenteditable=\"true\"></span>\n" +
                "              </div>\n" +
                "          </div>\n" +
                "      </div>\n" +
                "      <div id=\"editorContainer\" style=\"font-size: 18px;line-height: 1.8;\"></div>", "/UploadFile/MinutesTemplate/red.png");
        public String name, value, img;

        DEFAULT_MEETING_MINUTES_TEMPLATE_DATA(String name, String value, String img) {
            this.name = name;
            this.value = value;
            this.img = img;
        }
    }


    static {

        Map<String, String> logMap = new HashMap<>();
        logMap.put("roomNo", "会议室id");
        logMap.put("pageNo", "页码");
        logMap.put("pageSize", "页数");
        logMap.put("endTime", "结束时间");
        logMap.put("openTime", "开始时间");
        logMap.put("meetingSearch", "会议查询参数");
        logMap.put("meetingId", "会议id");
        logMap.put("meetingID", "会议id");
        logMap.put("shoutSearch", "呼叫查询参数");
        logMap.put("noticeSearch", "通知查询参数");
        logMap.put("voteSearch", "投票查询参数");
        logMap.put("topicId", "会议议题id");
        logMap.put("topicID", "会议议题id");
        logMap.put("isTiming", "是否定时");
        logMap.put("datumSearch", "文件查询参数");
        logMap.put("catalogueId", "编号id");
        logMap.put("meetingTopicSearch", "会议议题查询参数");
        logMap.put("year", "年份");
        logMap.put("search", "查询参数");
        logMap.put("startMonth", "开始月份");
        logMap.put("endMonth", "结束月份");
        logMap.put("depId", "部门id");
        logMap.put("newPwd", "新密码");
        logMap.put("oldPwd", "原密码");
        logMap.put("userId", "用户id");
        logMap.put("permitStatus", "授权状态");
        logMap.put("tenantId", "租户id");
        logMap.put("nodeId", "设备id");
        logMap.put("tenantName", "租户名称");
        logMap.put("pageNum", "页码");
        logMap.put("afterScreenId", "后屏id");
        logMap.put("beforeScreenId", "前屏id");
        logMap.put("onlyMeetingServiceUser", "只支持会议服务用户");
        logMap.put("departmentId", "部门id");
        logMap.put("meetingStatuses", "会议状态列表");
        logMap.put("meetingTemplateId", "会议模板id");
        logMap.put("templateName", "模板名称");
        logMap.put("title", "标题");
        logMap.put("userSearch", "搜索条件");
        logMap.put("userType", "用户类型");
        logMap.put("bigScreenId", "大屏id");
        logMap.put("beforeScreen", "前屏");
        logMap.put("afterScreen", "后屏");
        logMap.put("searchUser", "用户");
        logMap.put("searchTitle", "标题");
        logMap.put("configName", "配置名");
        logMap.put("configValue", "配置内容");
        logMap.put("ids", "id列表");
        logMap.put("pkid", "id");
        logMap.put("voteItems", "投票项");
        logMap.put("timing", "定时");
        logMap.put("doneType", "投票生效");
        logMap.put("isMultiple", "是否多选");
        logMap.put("sort", "序号");
        logMap.put("vTitle", "标题");
        logMap.put("vItemType", "项类型");
        logMap.put("defaultItemName", "默认项");
        logMap.put("AMethod", "未投票默认");
        logMap.put("userIds", "用户id列表");
        logMap.put("meetingIds", "会议id列表");
        logMap.put("topicIds", "议题id列表");
        logMap.put("datumIds", "资料id列表");
        logMap.put("meetingDatumIds", "资料id列表");
        logMap.put("voteIds", "投票id列表");
        logMap.put("nodeIds", "终端id列表");

        logMap.put("deviceMac", "设备MAC");
        logMap.put("deviceIp", "设备IP");
        logMap.put("level", "用户级别");
        logMap.put("number", "包含数字");
        logMap.put("letter", "包含字母");
        logMap.put("special", "包含特殊字符");
        logMap.put("minLength", "最小长度");
        logMap.put("maxLength", "最大长度");




        ApiParamExplainMap = Collections.unmodifiableMap(logMap);
    }



}

