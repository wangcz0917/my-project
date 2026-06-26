package com.deskmedia.enumer;

/**
 * @author chen.x.m
 * @date 2019/9/18-10:52
 */
public enum ParameterConfigEnum {
    /**
     * 枚举类型( code, "名称", PNO)
     */

    //基础配置
    MEETING_NOTICE_TYPE(1111, "会议通知类型", "MeetingNoticeType"),
    MEETING_SIGN_QR_CODE(1112, "签到二维码访问地址", "SignQrCode"),
    MEETING_REMINDER_MINUTE(1113, "会议开始提前提醒时间(分钟)", "MeetingReminderMinute"),


    //短信配置
    ALIYUN_SMS_TEMPLATE_ID(1211,"阿里云短信服务模板Id",  "AliyunSmsTemplateId"),
    ALIYUN_SMS_SIGN_NAME(1212,"阿里云短信服务签名",  "AliyunSmsSignName"),
    ALIYUN_SMS_ACCESS_KEY_ID(1213,"阿里云短信服务accessKeyId",  "AliyunSmsAccessKeyId"),
    ALIYUN_SMS_ACCESS_SECRET(1214,"阿里云短信服务accessSecret",  "AliyunSmsAccessSecret"),
    ALIYUN_SMS_RESIDUAL_COUNT(1215,"阿里云短信服务可用条数",  "AliyunSmsResidualCount"),
    //短信模板id
    ALIYUN_SMS_NAME(1251,"阿里云短信服务模板开头名称",  "AliyunSmsSignName"),
    ALIYUN_SMS_MEETING_START_CODE(1252,"会议开始提醒模板CODE",  "AliyunSmsMeetingStartCode"),
    ALIYUN_SMS_MEETING_LINK_CODE(1253,"会议开始提醒模板CODE带确认参会链接",  "AliyunSmsMeetingLinkCode"),
    ALIYUN_SMS_MODIFY_PHONE_CODE(1254,"修改手机号模板CODE",  "AliyunSmsModifyPhoneCode"),
    ALIYUN_SMS_USER_LOGIN_CODE(1255,"UserLogin",  "AliyunSmsUserLoginCode"),
    ALIYUN_SMS_MEETING_CANCEL_CODE(1256,"取消会议模板CODE",  "AliyunSmsMeetingCancelCode"),
    ALIYUN_SMS_MEETING_CHANGE_CODE(1257,"修改会议模板CODE",  "AliyunSmsMeetingChangeCode"),
    ALIYUN_SMS_MEETING_AUDIT_CODE(1258,"会议审核通知CODE",  "AliyunSmsMeetingAuditCode"),
    ALIYUN_SMS_MEETING_AUDITOK_CODE(1259,"会议审核通过通知CODE",  "AliyunSmsMeetingAuditokCode"),
    ALIYUN_SMS_MEETING_AUDITFAIL_CODE(1259,"会议审核不通过通知CODE",  "AliyunSmsMeetingAuditfailCode"),


    //语音配置
    ALIYUN_CALL_TEMPLATE_ID(1216,"阿里云语音服务模板Id",  "AliyunCallTemplateId"),
    ALIYUN_CALL_CALLED_SHOW_NUMBER(1217,"阿里云语音呼叫被显号码",  "AliyunCallCalledShowNumber"),
    ALIYUN_CALL_ACCESS_KEY_ID(1218,"阿里云语音服务accessKeyId",  "AliyunCallAccessKeyId"),
    ALIYUN_CALL_ACCESS_SECRET(1219,"阿里云语音服务accessSecret",  "AliyunCallAccessSecret"),
    ALIYUN_CALL_PLAY_NUMBER(1220,"语音通知播放次数",  "AliyunCallPlayNumber"),



    //微信配置
    WX_PUBLIC_APP_ID (1311,"微信公众号AppId",  "PublicAppId"),
    WX_PUBLIC_APP_TOKEN (1312,"微信公众号Token",  "PublicAppToken"),
    WX_PUBLIC_APP_SECRET_KEY (1313,"微信公众号密钥secret",  "PublicAppSecretKey"),
    WX_PUBLIC_APP_AES_KEY (1314,"微信公众号aeskey",  "PublicEncodingAESKey"),

    WX_MINI_APP_ID  (1321,"微信小程序AppId",  "MiniAppId"),
    WX_MINI_APP_TOKEN (1322,"微信小程序Token",  "MiniAppToken"),
    WX_MINI_APP_SECRET_KEY (1323,"微信小程序密钥secret",  "MiniAppSecretKey"),
    WX_MINI_APP_AES_KEY (1324,"微信小程序aeskey",  "MiniAppAesKey"),
    WX_MINI_APP_MSG_DATA_FORMAT (1325,"微信小程序msgdataformat",  "MiniAppMsgDataFormat"),

    //微信模板id
    WX_ORDER_MEETING_CODE (1331,"微信会议室预约通知模板ID",  "WxOrderMeetingCode"),
    WX_MEETING_START_CODE (1332,"微信会议通知模板ID",  "WxMeetingStartCode"),
    WX_MEETING_CANCEL_CODE (1333,"微信会议取消通知模板ID",  "WxMeetingCancelCode"),
    WX_MEETING_CHANGE_CODE (1334,"微信会议变更通知模板ID",  "WxMeetingChangeCode"),


    //钉钉配置
    DD_SUITE_KEY (1411,"小程序suite_key",  "DingdingSuiteKey"),
    DD_SUITE_SECRET (1412,"小程序SuiteSecret",  "DingdingSuiteSecret"),
    DD_ENCODING_AES_KEY (1413,"回调加密密匙",  "DingdingEncodingAesKey"),//钉钉回调URL加解密用,应用的数据加密密钥
    DD_TOKEN (1414,"小程序Token",  "DingdingToken"),
    DD_NAME(1415,"小程序的名称","DingdingName"),
    DD_TEMPLATE_TYPE(1416,"钉钉通知消息模板类型","DdTemplateType"),
    DD_SUITE_Id (1417,"小程序suite_id",  "DingdingSuiteId"),
    DD_PRE_EVN_CORP_ID_LIST (1418,"测试企业的corpId",  "DdPreEvnCorpIdList"),
    DD_MY_CORP_ID (1419,"本公司的CorpID",  "DdMyCorpId"),//开发E应用所属企业的corpid。在开发者后台首页可以看到

    //邮箱配置
    EMAIL_SMTP_EMAIL_SERVER_HOST(1511,"Smtp邮箱服务器host",  "SmtpEmailServerHost"),
    EMAIL_SMTP_PROTOCOL (1512,"SmtpProtocol",  "SmtpProtocol"),
    EMAIL_SMTP_USER_NAME (1512,"邮箱服务器userName/发件人账号",  "SmtpUserName"),
    EMAIL_SMTP_PASSWORD (1512,"邮箱服务器password/发件人密码",  "SmtpPassword"),
    EMAIL_SMTP_PORT (1512,"邮箱服务器端口",  "SmtpPort"),
//    EMAIL_ADDRESSER_EMAIL (1513,"发件人邮箱地址" ,  "AddresserEmail"),
//    EMAIL_AUTHORIZATION_CODE (1514,"邮箱授权码",  "EmailAuthorizationCode"),

    //语录配置
    QUOTATION_PUSH(1611,"语录显示时间(分钟)",  "QuotationsPush"),

    //其他配置
    WE_CHAT_QRCODE(1701,"是否显示微信二维码",  "WeChatQrCode"),
    TERMINAL_VALUE(1701,"是否显示温度湿度",  "TerminalValue"),
    WEATHER(1701,"是否显示天气",  "Weather"),
    //安全认证 1、账号 2、手机 3、扫码 4、人脸  5、刷卡
    SIGN_CONFIG(1702,"是否显示人脸、刷卡、短信、扫码登录","AuthMethod"),
    WEBSOCKET_URL(1703,"WebSocket配置的Url地址","WebSocketUrl"),


    //会议开启结束定时任务开关
    AUTO_MEETING(1704,"会议定时任务",  "autoMeeting"),
    //语音识别开关
    VOICE_MEETING(1705,"语音识别开关",  "voiceMeeting")
    ;

    private Integer code;
    private String message;
    //标识符
    private String identifier;

    ParameterConfigEnum(Integer code, String message, String identifier) {
        this.code = code;
        this.message = message;
        this.identifier = identifier;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getIdentifier() {
        String str = this.identifier.trim();
        return str;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }
}
