package com.deskmedia.enumer.config;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.system.SystemUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.deskmedia.base.BaseEnum;
import com.deskmedia.base.ConstKit;
import com.deskmedia.enumer.PdfSlicingTypeEnum;
import com.deskmedia.enumer.ShowNameMethod;
import com.deskmedia.utils.MD5Utils;
import com.deskmedia.utils.ServerInfoUtils;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;
import lombok.extern.slf4j.Slf4j;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 系统参数配置项
 * @author chenjc
 * @date 2024/1/17 19:52
 */
@Slf4j
public enum SystemParamConfig implements BaseEnum<String, Object>{

    SYSTEM_NAME("系统名称", "无纸化后台管理系统"),
    SYSTEM_VERSION("系统版本", null),
    /**
     * 终端数量配置（终端最大数量限制，当前默认10）
     */
    NODE_NUMBER("终端数量配置", "840f5c3922cccdb4"),
    SHOW_NAME_METHOD("显示名称方式", ShowNameMethod.showNickname),
    ENABLE_MULTI_ROOM("启用多会议室功能", 0),
    OFFLINE_NODE_PAGE_VERSION("终端离线资源版本号", JSONObject.toJSONString(FileVersionConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),
    OFFLINE_BIGSCREEN_PAGE_VERSION("大屏离线资源版本号", JSONObject.toJSONString(FileVersionConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),
    OFFLINE_DOORPLATE_PAGE_VERSION("门牌离线资源版本号", JSONObject.toJSONString(FileVersionConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),
    WAITSCREEN_PAGE_VERSION("侯会屏离线资源版本号", JSONObject.toJSONString(FileVersionConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),
    MOBILE_PAGE_VERSION("手机端离线资源版本号", JSONObject.toJSONString(FileVersionConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),

    BIGSCREEN_LINEBREAK("大屏换行符",  "@"),
    ENABLED_MEDIA_MOBILE_DISK("启用席媒移动盘",  0),

    PDF_CONVER_IMAGE_METHOD("pdf切图方式",  PdfSlicingTypeEnum.ASPOSE.getType()),

    MEETING_NOTIFICATION_METHOD("通知方式",  MeetingNotificationMethodConfig.defaultConfig),

    TCP_TIMES_CONFIG("TCP次数延迟配置",  JSONObject.toJSONString(TcpTimesConfig.defaultConfig)),

    SPECIAL_CHARACTER_SWITCH("特殊字符开关",  0),

    WIFI_EINK_SERVICE_IP("WiFi墨水屏服务IP配置",  "http://192.168.88.3:90"),


    VERIFICATION_CODE("登录验证码开关",  JSONObject.toJSONString(VerificationCodeConfig.defaultConfig)),

    COM_PORT_CONFIG("COM口监听配置",  JSONObject.toJSONString(ComPortConfig.defaultConfig)),


    COM_TIMES_CONFIG("COM命令延迟配置",  3),

    MOBILE_APPLICATION_INDEX("手机端首页地址",  "http://192.168.88.3:8073/index.html"),

    ELECTRONIC_FENCE_VERSION_LIST("电子围栏版本",  JSONArray.toJSONString(ElectronicFenceVersionConfig.defaultConfig)),

    /**
     * 默认设备更新间隔（秒），既离线(更新状态时一般为平板上的2倍)
     */
    EQUMONITORING_OFFLINE_TIME("上报时间间隔",  -1),

    EQUMONITORING_HISTORY_TIME("监控历史保留时间",  1),

    BLUETOOTH_DIALOG("电子围栏提示框",  1),

    BATTERY_LOW("电量提醒阈值",  20),

    ALI_YUN_SMS_CONFIG("阿里云短信消息配置",  JSONObject.toJSONString(AliYunSmsConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),
    ALI_YUN_CALL_CONFIG("阿里云语音消息配置",  JSONObject.toJSONString(AliYunCallConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),
    EMAIL_MESSAGE_CONFIG("邮件消息配置",  JSONObject.toJSONString(EmailMessageConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),

    KLK_WHITE_BORROW_NODE("可立控别名白名单",  null),

    NODE_THEME_LIST_CONFIG("终端主题列表",  JSONObject.toJSONString(NodeThemeListConfig.nodeThemeListConfigList)),

    ANDROID_APP_VERSION("安卓客户端版本", JSONObject.toJSONString(FileVersionConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),
    MOBILE_APP_VERSION("安卓手机客户端版本", JSONObject.toJSONString(FileVersionConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),

    WINDOWS_APP_VERSION("windows客户端版本", JSONObject.toJSONString(FileVersionConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),
    WINDOWS_QT_APP_VERSION("windows客户端版本（QT）", JSONObject.toJSONString(FileVersionConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),

    LINUX_APP_VERSION("linux客户端版本", JSONObject.toJSONString(FileVersionConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),

    BIGSCREEN_APP_VERSION("大屏客户端版本", JSONObject.toJSONString(FileVersionConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),

    DOORPLATE_APP_VERSION("门牌客户端版本", JSONObject.toJSONString(FileVersionConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),

    MQTT_CONFIG("MQTT配置", JSONObject.toJSONString(MqttConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty)),
    VOICE_CONFIG("语音识别配置", false),




    ENABLE_LOG_RECORD("启用日志记录", 0),

    SYSTEM_LEVEL_SWITCH("启用系统等级开关", true, true),
    SYSTEM_LEVEL("系统等级", CollUtil.getLast(SystemLevelOptionConfig.systemLevelOptionConfig).getOptionValue(), true),
    SYSTEM_LEVEL_CONFIG("系统等级配置", JSONObject.toJSONString(new SystemLevelConfig().setLevelConfigName("系统等级").setLevelConfigOptinosList(SystemLevelOptionConfig.systemLevelOptionConfig), SerializerFeature.WriteNullStringAsEmpty)),
    USER_LEVEL_CONFIG("用户等级配置", JSONObject.toJSONString(new UserLevelConfig().setLevelConfigName("用户等级").setLevelConfigOptinosList(UserLevelOptionConfig.userLevelOptionConfigList), SerializerFeature.WriteNullStringAsEmpty)),
    MEETING_LEVEL_CONFIG("会议等级配置", JSONObject.toJSONString(new MeetingLevelConfig().setLevelConfigName("会议等级").setLevelConfigOptinosList(MeetingLevelOptionConfig.meetingLevelOptionConfig), SerializerFeature.WriteNullStringAsEmpty)),
    //单位：天
    USER_PASSWORD_EXPIRE("用户密码过期时间", 90, true),
    //单位：分钟
    USER_LOGIN_EXPIRE("用户登陆超时时间", 30, true),

    USER_LOGIN_FAIL_TIME("登录失败次数", 5, true),

    USER_LOGIN_FAIL_LOCK_TIME("登录失败锁定时间", 30, true),

    //当系统一些必要初始化流程完成后将该标识才能使用系统功能（如系统参数审核完成）
    SYSTEM_INITIALIZED_FLAG("系统初始化完成标记", false),

    LOG_BACKUP_PATH("日志备份路径", System.getProperty("os.name").toLowerCase().contains("windows") ? "C:/DeskMedia/meeting/system/logs" : "/home/meeting/system/logs", true),
    LOG_BACKUP_SIZE("日志备份大小", 10240, true),
    LOG_DUMP_PATH("日志转存路径", System.getProperty("os.name").toLowerCase().contains("windows") ? "C:/DeskMedia/meeting/system/logs/dump" : "/home/meeting/system/logs/dump", true),
    USER_DEFAULT_PASSWORD("用户默认密码", MD5Utils.md5("DeskMedia123@")),

    USER_PASSWORD_STRATEGY("用户密码策略", JSONArray.toJSONString(UserPasswordStrategyConfig.configList, SerializerFeature.WriteNullStringAsEmpty), true),

    XTADMIN_LOGIN_DEVICE_CONFIG("系统管理员设备配置", JSONArray.toJSONString(LoginDeviceConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty), true),
    SQADMIN_LOGIN_DEVICE_CONFIG("授权管理员设备配置", JSONArray.toJSONString(LoginDeviceConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty), true),
    SJADMIN_LOGIN_DEVICE_CONFIG("审计管理员设备配置", JSONArray.toJSONString(LoginDeviceConfig.defaultConfig, SerializerFeature.WriteNullStringAsEmpty), true),

    API_PARAM_EXPLAIN("接口参数说明", JSONObject.toJSONString(ConstKit.ApiParamExplainMap)),
    ;

    Object defaultValue;
    String name;

    /**
     * 根据安全要求，部分参数需授权管理员审核后系统方能正常使用
     */
    Boolean needAuthorize = false;
    SystemParamConfig(String name, Object defaultValue) {
        this.defaultValue = defaultValue;
        this.name = name;
    }

    SystemParamConfig(String name, Object defaultValue, Boolean needAuthorize) {
        this.defaultValue = defaultValue;
        this.name = name;
        this.needAuthorize = needAuthorize;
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

    public Boolean getNeedAuthorize() {
        return needAuthorize;
    }

    /**
     * 通知方式配置
     */
    @Data
    @Accessors(chain = true)
    public static class MeetingNotificationMethodConfig{

        /**
         * 是否启用
         */
        private Boolean enable;

        /**
         * 通知方式累加值
         * @see com.deskmedia.enumer.NotificationMethod
         */
        private Integer methods;

        /**
         * 默认配置
         */
        public static Integer defaultConfig = 0;
    }


    /**
     * TCP次数延迟配置
     */
    @Data
    @Accessors(chain = true)
    public static class TcpTimesConfig{

        /**
         * 上升次数
         */
        private Integer riseTimes;
        /**
         * 下降次数
         */
        private Integer declineTimes;
        /**
         * 停止次数
         */
        private Integer stopTimes;
        /**
         * 每次延迟时间，单位毫秒
         */
        private Integer latency;

        /**
         * 默认配置
         */
        public static TcpTimesConfig defaultConfig = new TcpTimesConfig().setRiseTimes(3).setDeclineTimes(3).setStopTimes(2).setLatency(500);
    }


    /**
     * 登录验证码开关
     */
    @Data
    @Accessors(chain = true)
    public static class VerificationCodeConfig{

        /**
         * 上升次数
         */
        private Boolean isOpenDrawing;
        /**
         * 下降次数
         */
        private Boolean isOpenStrongCheck;

        /**
         * 默认配置
         */
        public static VerificationCodeConfig defaultConfig = new VerificationCodeConfig().setIsOpenDrawing(false).setIsOpenStrongCheck(false);
    }


    /**
     * COM口监听配置
     */
    @Data
    @Accessors(chain = true)
    public static class ComPortConfig{

        /**
         * 是否启用
         */
        private Boolean enable;
        /**
         * com端口
         */
        private String comPort;

        /**
         * 波特率
         */
        private Integer baudRate;


        /**
         * 默认配置
         */
        public static ComPortConfig defaultConfig = new ComPortConfig().setEnable(false).setComPort("com1").setBaudRate(9600);
    }


    /**
     * COM口监听配置
     */
    @Data
    @Accessors(chain = true)
    public static class ElectronicFenceVersionConfig{

        /**
         * 版本名
         */
        private String versionName;

        /**
         * 版本号
         */
        private String versionValue;

        /**
         * 默认配置
         */
        public static List<ElectronicFenceVersionConfig> defaultConfig = Arrays.asList(new ElectronicFenceVersionConfig().setVersionName("电子围栏1.0版本").setVersionValue("1"), new ElectronicFenceVersionConfig().setVersionName("电子围栏2.0版本").setVersionValue("2"));
    }



    /**
     * 文件版本配置
     */
    @Data
    @Accessors(chain = true)
    public static class FileVersionConfig {

        /**
         * 版本号
         */
        private String version;

        /**
         * 存储路径
         */
        private String path;

        public static FileVersionConfig defaultConfig = new FileVersionConfig().setPath("").setVersion("0");

    }




    /**
     * 阿里云短信消息配置
     */
    @Data
    @Accessors(chain = true)
    @FieldNameConstants
    public static class AliYunSmsConfig{
        /**
         * 短信accessKeyId
         */
        private String aliYunSmsAccessKeyId;
        /**
         * 短信accessSecret
         */
        private String aliYunSmsAccessSecret;
        /**
         * 用户登录
         */
        private String aliYunSmsUserLoginCode;
        /**
         * 会议开始确认参会链接
         */
        private String aliYunSmsMeetingLinkCode;
        /**
         * 会议审核通知CODE
         */
        private String aliYunSmsMeetingAuditCode;
        /**
         * 修改手机号模板CODE
         */
        private String aliYunSmsModifyPhoneCode;
        /**
         * 取消会议模板CODE
         */
        private String aliYunSmsMeetingCancelCode;
        /**
         * 会议开始提醒模板
         */
        private String aliYunSmsMeetingStartCode;
        /**
         * 短信模板开头名称
         */
        private String aliYunSmsSignName;
        /**
         * 会议审核通过通知CODE
         */
        private String aliYunSmsMeetingAuditOkCode;
        /**
         * 会议审核不通过通知CODE
         */
        private String aliYunSmsMeetingAuditFailCode;
        /**
         * 修改会议模板CODE
         */
        private String aliYunSmsMeetingChangeCode;

        /**
         * 默认配置
         */
        public static AliYunSmsConfig defaultConfig = new AliYunSmsConfig();
    }



    /**
     * 阿里云语音消息配置
     */
    @Data
    @Accessors(chain = true)
    @FieldNameConstants
    public static class AliYunCallConfig{
        /**
         * 语音accessKeyId
         */
        private String aliyunCallAccessKeyId;
        /**
         * 语音accessSecret
         */
        private String aliyunCallAccessSecret;

        /**
         * 默认配置
         */
        public static AliYunCallConfig defaultConfig = new AliYunCallConfig();
    }



    /**
     * 邮件消息配置
     */
    @Data
    @Accessors(chain = true)
    @FieldNameConstants
    public static class EmailMessageConfig {
        /**
         * 邮箱服务器password
         */
        private String password;
        /**
         * 邮箱服务器userName
         */
        private String userName;
        /**
         * Smtp邮箱服务器host
         */
        private String serverHost;
        /**
         * 邮箱协议
         */
        private String protocol;
        /**
         * 邮箱服务器端口
         */
        private String port;

        /**
         * 默认配置
         */
        public static EmailMessageConfig defaultConfig = new EmailMessageConfig();
    }



    /**
     * MQTT服务配置
     */
    @Data
    @Accessors(chain = true)
    @FieldNameConstants
    public static class MqttConfig {

        /**
         * MQTT后端是否开启
         */
        private Boolean mqttServerOpen;

        /**
         * MQTT前端是否开启
         */
        private Boolean mqttClientOpen;
        /**
         * 服务地址
         */
        private String mqttServerUrl;
        /**
         * 服务用户名
         */
        private String mqttServerUserName;
        /**
         * 服务密码
         */
        private String mqttServerPassword;
        /**
         * 订阅主题
         */
        private String mqttServerTopics;
        /**
         * PAD主题
         */
        private String mqttServerPadTopic;


        /**
         * 默认配置
         */
        public static MqttConfig defaultConfig = new MqttConfig();
    }




    /**
     * 终端主题列表
     */
    @Data
    @Accessors(chain = true)
    @FieldNameConstants
    public static class NodeThemeListConfig{
        /**
         * 主题名
         */
        private String name;
        /**
         * 主题值（标识）
         */
        private String value;

        /**
         * 默认配置
         */
        public static List<NodeThemeListConfig> nodeThemeListConfigList = Arrays.asList(new NodeThemeListConfig().setName("蓝色").setValue("b"), new NodeThemeListConfig().setName("红色").setValue("r"));
    }


    /**
     * 系统级别配置
     */
    @Data
    @Accessors(chain = true)
    @FieldNameConstants
    public static class SystemLevelConfig {
        /**
         * 级别配置名
         */
        private String levelConfigName;

        /**
         * 级别配置项
         */
        private List<SystemLevelOptionConfig> levelConfigOptinosList;

    }

    /**
     * 系统级别选项配置
     */
    @Data
    @Accessors(chain = true)
    @FieldNameConstants
    public static class SystemLevelOptionConfig {

        /**
         * 等级项名称
         */
        private String optionName;

        /**
         * 等级项值
         */
        private Integer optionValue;

        /**
         * 允许的用户等级项值
         */
        private String allowUserValue;

        /**
         * 允许的会议等级项值
         */
        private String allowMeetingValue;

        /**
         * 是否保密
         */
        private Boolean secret;

        /**
         * 系统等级选项默认配置
         */
        public static List<SystemLevelOptionConfig> systemLevelOptionConfig = Arrays.asList(
                new SystemLevelOptionConfig().setOptionName("机密").setOptionValue(1).setAllowUserValue("1,2,3,4").setAllowMeetingValue("1,2,3,4").setSecret(true),
                new SystemLevelOptionConfig().setOptionName("秘密").setOptionValue(2).setAllowUserValue("2,3,4").setAllowMeetingValue("2,3,4").setSecret(true),
                new SystemLevelOptionConfig().setOptionName("内部").setOptionValue(3).setAllowUserValue("3,4").setAllowMeetingValue("3,4").setSecret(false),
                new SystemLevelOptionConfig().setOptionName("非密").setOptionValue(4).setAllowUserValue("4").setAllowMeetingValue("4").setSecret(false)
        );

    }


    /**
     * 系统级别配置
     */
    @Data
    @Accessors(chain = true)
    @FieldNameConstants
    public static class MeetingLevelConfig {
        /**
         * 级别配置名
         */
        private String levelConfigName;

        /**
         * 级别配置项
         */
        private List<MeetingLevelOptionConfig> levelConfigOptinosList;

    }

    /**
     * 系统级别选项配置
     */
    @Data
    @Accessors(chain = true)
    @FieldNameConstants
    public static class MeetingLevelOptionConfig {

        /**
         * 等级项名称
         */
        private String optionName;

        /**
         * 等级项值
         */
        private Integer optionValue;

        /**
         * 允许的用户等级项值
         */
        private String allowUserValue;

        /**
         * 是否保密
         */
        private Boolean secret;

        /**
         * 系统等级选项默认配置
         */
        public static List<MeetingLevelOptionConfig> meetingLevelOptionConfig = Arrays.asList(
                new MeetingLevelOptionConfig().setOptionName("机密").setOptionValue(1).setAllowUserValue("1,2").setSecret(true),
                new MeetingLevelOptionConfig().setOptionName("秘密").setOptionValue(2).setAllowUserValue("1,2,3").setSecret(true),
                new MeetingLevelOptionConfig().setOptionName("内部").setOptionValue(3).setAllowUserValue("1,2,3,4").setSecret(false),
                new MeetingLevelOptionConfig().setOptionName("非密").setOptionValue(4).setAllowUserValue("1,2,3,4").setSecret(false)
        );

    }


    /**
     * 人员级别配置
     */
    @Data
    @Accessors(chain = true)
    @FieldNameConstants
    public static class UserLevelConfig {
        /**
         * 级别配置名
         */
        private String levelConfigName;

        /**
         * 级别配置项
         */
        private List<UserLevelOptionConfig> levelConfigOptinosList;

    }

    /**
     * 人员级别选项配置
     */
    @Data
    @Accessors(chain = true)
    @FieldNameConstants
    public static class UserLevelOptionConfig {

        /**
         * 等级项名称
         */
        private String optionName;

        /**
         * 等级项值
         */
        private Integer optionValue;


        /**
         * 系统等级选项默认配置
         */
        public static List<UserLevelOptionConfig> userLevelOptionConfigList = Arrays.asList(
                new UserLevelOptionConfig().setOptionName("核心").setOptionValue(1),
                new UserLevelOptionConfig().setOptionName("重要").setOptionValue(2),
                new UserLevelOptionConfig().setOptionName("一般").setOptionValue(3),
                new UserLevelOptionConfig().setOptionName("非密").setOptionValue(4)
        );

    }


    /**
     * 用户密码策略配置
     */
    @Data
    @Accessors(chain = true)
    @FieldNameConstants
    public static class UserPasswordStrategyConfig {

        /**
         * 人员等级
         */
        private Integer level;

        private Boolean number;
        private Boolean letter;
        private Boolean special;
        private Integer minLength;
        private Integer maxLength;


        /**
         * 用户密码策略默认配置
         */
        public static List<UserPasswordStrategyConfig> configList = Arrays.asList(
                new UserPasswordStrategyConfig().setLevel(1).setNumber(true).setLetter(true).setSpecial(true).setMinLength(10).setMaxLength(16),
                new UserPasswordStrategyConfig().setLevel(2).setNumber(true).setLetter(true).setSpecial(true).setMinLength(10).setMaxLength(16),
                new UserPasswordStrategyConfig().setLevel(3).setNumber(true).setLetter(true).setSpecial(true).setMinLength(8).setMaxLength(16),
                new UserPasswordStrategyConfig().setLevel(4).setNumber(true).setLetter(true).setSpecial(false).setMinLength(6).setMaxLength(16)
        );

    }

    /**
     * 登录设备配置
     */
    @Data
    @Accessors(chain = true)
    @FieldNameConstants
    public static class LoginDeviceConfig {

        /**
         * 设备mac
         */
        private String deviceMac;
        /**
         * 设备IP
         */
        private String deviceIp;

        /**
         * 默认登录配置
         */
        public final static LoginDeviceConfig defaultConfig = new LoginDeviceConfig();

        static {

            try {
                List<InetAddress> inetAddresses = ServerInfoUtils.getInetAddresses();
                Set<String> hostAddress = inetAddresses.stream().filter(e -> !(e instanceof Inet6Address)).map(InetAddress::getHostAddress).collect(Collectors.toSet());
                Set<String> macAddress = inetAddresses.stream().filter(e -> !(e instanceof Inet6Address)).map(ServerInfoUtils::getMacByInetAddress).collect(Collectors.toSet());
                defaultConfig.setDeviceIp(CollUtil.join(hostAddress, ","));
                defaultConfig.setDeviceMac(CollUtil.join(macAddress, ","));
            } catch (Exception e) {
                log.warn("在初始化系统参数时，获取服务器网卡信息失败", e);
            }
        }
    }

}