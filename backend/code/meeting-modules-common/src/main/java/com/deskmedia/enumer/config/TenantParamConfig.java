package com.deskmedia.enumer.config;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.deskmedia.base.BaseEnum;
import com.deskmedia.enumer.DoorPlateLoginMethodEnum;
import com.deskmedia.enumer.ShowNameMethod;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 租户参数配置项
 * @author chenjc
 * @date 2024/1/17 19:52
 */
public enum TenantParamConfig implements BaseEnum<String, Object>{

    /**
     * 租户LOGO配置
     *
     */
    TENANT_LOGO_CONFIG("租户LOGO配置", null),

    /**
     * 微信公众号配置
     */
    WECHAT_PUBLIC_CONFIG("微信公众号配置", JSONObject.toJSONString(WeComConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),

    /**
     * 微信小程序配置
     */
    WECHAT_MINIAPP_CONFIG("微信小程序配置", JSONObject.toJSONString(WechatMiniAppConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),

    /**
     * 企业微信应用配置
     */
    WECOM_APPLICATION_CONFIG("企业微信应用配置", JSONObject.toJSONString(WeComConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),

    /**
     * 钉钉应用配置
     */
    DINGDING_APPLICATION_CONFIG("钉钉应用配置", JSONObject.toJSONString(DingTalkAppConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),

    /**
     * 启用语音识别
     */
    ENABLE_SPEECH_RECOGNITION("启用语音识别", null),
    /**
     * 语音识别数据websocket地址
     */
    SPEECH_RECOGNITION_WSURL("语音识别WS地址", "ws://192.168.88.3:8078/asr/ws"),


    /**
     * 启用WiFi白名单
     */
    ENABLE_WIFI_WHITE_LIST("启用WiFi白名单", 0),


    /**
     * 设备参数-鸿蒙平板定时开机
     */
    DEVICE_HARMONY_PAD_TIMING_POWERON("鸿蒙平板定时开机", null),

    /**
     * 设备参数-荣耀平板定时开机
     */
    DEVICE_HONOR_PAD_TIMING_POWERON("荣耀平板定时开机", null),

    /**
     * 设备参数-联想平板定时关机
     */
    DEVICE_LENOVO_PAD_TIMING_POWERON("联想平板定时关机", null),

    /**
     * 设备参数-联想平板定时关机
     */
    DEVICE_LENOVO_PAD_TIMING_POWEROFF("联想平板定时关机", null),

    /**
     * 设备参数-平板壁纸
     */
    DEVICE_PAD_WALLPAPER_IMAGE("平板壁纸", null),

    /**
     * 设备参数-平板屏保
     */
    DEVICE_PAD_SCREENSAVERS_IMAGE("平板屏保", null),

    /**
     * 设备参数-应用启动背景图
     */
    APP_LAUNCH_BACKGROUND_IMG("应用启动背景图", null),

    /**
     * 电子白板背景
     */
    WHITE_BOARD_BACKGROUND("电子白板背景", null),


    /**
     * 网站浏览配置
     */
    WEBSITE_BROWSER_CONFIG("网站浏览配置", JSONArray.toJSONString(WebsiteBrowserConfig.defaultConfig)),


    /**
     * 会议资料目录最大深度
     */
    MEETING_DATUM_CATALOGUE_MAX_DEPTH("会议资料目录最大深度", 5),

    /**
     * 显示名称方式
     */
    SHOW_NAME_METHOD("显示名称方式", ShowNameMethod.showNickname),

    /**
     * 微信消息配置
     */
    WECHAT_PUBLIC_MESSAGE_CONFIG("微信消息配置",  JSONObject.toJSONString(WechatPublicMessageConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),

    /**
     * 人脸相似度值
     */
    USER_FACE_SIMILARITY("人脸相似度值", 0.9),

    /**
     * 启用语音识别结果总结摘要-千问
     */
    ENABLE_ABSTRACT("启用总结摘要", 0),
    /**
     * 千问apikey
     */
    QIANWEN_APIKEY("千问apikey", ""),

    /**
     * 门牌登录方式配置
     */
    DOOR_PLATE_LOGIN_METHOD("门牌登录方式配置", Arrays.stream(DoorPlateLoginMethodEnum.values()).filter(e -> !DoorPlateLoginMethodEnum.face_login.equals( e)).map(DoorPlateLoginMethodEnum::getValue).reduce(0, Integer::sum).toString())
    ;

    Object defaultValue;
    String name;
    TenantParamConfig(String name, Object defaultValue) {
        this.name = name;
        this.defaultValue = defaultValue;
    }


    @Override
    public Object getValue() {
        return this.defaultValue;
    }

    @Override
    public BaseEnum setValue(Object value) {
        this.defaultValue = value;
        return this;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public BaseEnum setName(String name) {
        this.name = name;
        return this;
    }


    /**
     * 桌牌配置
     */
    @Data
    @Accessors(chain = true)
    public static class WebsiteBrowserConfig{

        //网站名称
        private String websiteName;
        //网站地址
        private String websiteUrl;
        //true:chrome打开,false:IE打开
        private Boolean chrome;

        //默认配置
        public static List<WebsiteBrowserConfig> defaultConfig = Collections.singletonList(new WebsiteBrowserConfig().setWebsiteName("席媒控股").setWebsiteUrl("http://www.hzdeskmedia.cn").setChrome(true));

    }

    /**
     * 微信公众号配置
     */
    @Data
    @Accessors(chain = true)
    public static class WechatPublicAccountsConfig{

        //微信公众号密钥secret
        private String publicAppSecretKey;
        //微信公众号aeskey
        private String publicEncodingAESKey;
        //微信公众号Token
        private String publicAppToken;
        //微信公众号AppId
        private String publicAppId;

        /**
         * 默认配置
         */
        public static WechatPublicAccountsConfig defaultConfig = new WechatPublicAccountsConfig();

    }

    /**
     * 微信公众号配置
     */
    @Data
    @Accessors(chain = true)
    public static class WechatMiniAppConfig{

        //微信小程序密钥secret
        private String miniAppSecretKey;
        //微信小程序Token
        private String miniAppToken;
        //微信小程序aeskey
        private String miniAppAesKey;
        //微信小程序AppId
        private String miniAppId;


        /**
         * 默认配置
         */
        public static WechatMiniAppConfig defaultConfig = new WechatMiniAppConfig();

    }


    /**
     * 企业微信配置
     */
    @Data
    @Accessors(chain = true)
    public static class WeComConfig{
        //企业微信CORPID
        private String corpId;
        //企业微信应用ID
        private String agentId;
        //企业微信应用Secret
        private String secret;
        //企业微信接收消息服务器地址
        private String receiveMessageServerUrl;
        //企业微信接收消息Token
        private String receiveMessageToken;
        //企业微信接收消息AesKey
        private String receiveMessageAesKey;


        /**
         * 默认配置
         */
        public static WeComConfig defaultConfig = new WeComConfig();

        /**
         * 企业微信接口请求路径
         */
        public static String INTERFACE_REQUIR = "https://qyapi.weixin.qq.com/cgi-bin";

        /**
         * 获取AccessToken接口请求路径
         */
        public static String INTERFACE_TOKEN = "/gettoken";

        /**
         * 获取部门列表接口请求路径
         */
        public static String INTERFACE_DEPARTMENT_LIST = "/department/list";

        /**
         * 获取部门人员列表接口请求路径
         */
        public static String INTERFACE_USER_LIST = "/user/list";

        /**
         * 用户userid转openid请求路径
         */
        public static String INTERFACE_CONVERT_TO_OPENID = "/user/convert_to_openid";

    }


    /**
     * 钉钉应用配置
     */
    @Data
    @Accessors(chain = true)
    public static class DingTalkAppConfig{
        //dingtalk.corpId
        private String corpId;
        //dingtalk.token
        private String token;
        //dingtalk.appSecret
        private String appSecret;
        //dingtalk.agentId
        private String agentId;
        //dingtalk.aesKey
        private String aesKey;
        //dingtalk.appKey
        private String appKey;
        //钉钉会议预约消息推送地址配置
        private String dingPushUrl;


        /**
         * 默认配置
         */
        public static DingTalkAppConfig defaultConfig = new DingTalkAppConfig();
    }



    /**
     * 微信消息配置
     */
    @Data
    @Accessors(chain = true)
    @FieldNameConstants
    public static class WechatPublicMessageConfig {

        /**
         * 微信会议通知模板ID
         */
        private String wxMeetingStartCode;
        /**
         * 微信会议变更通知模板ID
         */
        private String wxMeetingChangeCode;
        /**
         * 微信会议室预约通知模板ID
         */
        private String wxOrderMeetingCode;
        /**
         * 微信会议室预约通知模板ID
         */
        private String wxMeetingCancelCode;

        /**
         * 默认配置
         */
        public static WechatPublicMessageConfig defaultConfig = new WechatPublicMessageConfig();
    }


}