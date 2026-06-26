package com.deskmedia.enumer.config;


import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseEnum;
import com.deskmedia.enumer.DatumSaveWay;
import com.deskmedia.enumer.MeetingUnitEnum;
import com.deskmedia.enumer.ThemeType;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

/**
 * 会议参数配置项
 * @author chenjc
 * @date 2024/1/17 19:52
 */
public enum MeetingParamConfig implements BaseEnum<String, Object> {

    /**
     * 会议单位：会议模式、议题模式
     */
    MEETING_UNIT("会议单位", MeetingUnitEnum.meeting.getValue()),

    /**
     * 登入方式：指纹、人脸、账号密码、直接
     */
    LOGIN_METHOD("用户登入方式",null),

    /**
     * 计时器配置：同屏或者协同的时候是否显示汇报时间倒计时
     */
    SHOW_TIMER("计时器配置", JSONObject.toJSONString(ShowTimerConfig.defaultConfig)),

    /**
     * 文件水印配置：开启
     */
    ENABLE_FILE_WATERMARK("文件水印配置",0),

    /**
     * 启用资料查看权限：启动，上传资料就可以选择对应人员查看对应资料
     */
    ENABLE_FILE_AUTHORITY("启用资料查看权限",0),

    /**
     * 启动会议自动开关：开启，会议到时间自动开启，到结束时间就自动结束
     */
    ENABLE_AUTO_OPEN_CLOSE("启动会议自动开关", 0),

    /**
     * 电子围栏监控 0:开启，1：关闭，-1：功能关闭
     */
    ENABLE_ELECTRONIC_FENCE("电子围栏监控", -1),

    /**
     * 启动自动删除离线文件开关：开启删除离线文件开关，会议结束或者退出无纸化系统会自动删除会议文件，在进去系统的时候也要进行判断此会议是否结束，如果结束也要自动删除
     */
    ENABLE_CLEAR_OFFLINE_FILE("启动自动删除离线文件", 0),

    /**
     * 禁止文件下载开关：如果启动，在上传文件的时候可以选择文件是否离线查看
     */
    DISABLE_FILE_DOWNLOAD("禁止文件下载开关", 0),

    /**
     * 启用二级密码验证
     */
    ENABLE_SECOND_LEVEL_PASS("启用二级密码验证", 0),

    /**
     * 来宾名称配置：配置来宾显示名称，默认”来宾“
     */
    GUEST_NAME("来宾名称配置", "来宾"),



    /**
     * pad主题
     */
    THEME_PAD("pad主题", ThemeType.BLUE.getValue()),

    /**
     * 大屏主题
     */
    THEME_BIGSCREEN("大屏主题", ThemeType.BLUE.getValue()),

    /**
     * 升降器主题
     */
    THEME_ELEVATOR("b",ThemeType.BLUE.getValue()),



    /**
     * 启动会议预开始
     */
    ENABLE_MEETING_PREP_START("启动会议预开始", 0),


    /**
     * 会议资料保存方式
     */
    DATUM_SAVE_METHOD("会议资料保存方式", DatumSaveWay.NEW_FILE.getValue()),


    /**
     * 保密会议
     */
    ENABLE_SECRECY_MEETING("是否保密会议", 0),

    /**
     * 资料加密配置
     */
    DATUM_ENCRYPT_CONFIG("资料加密配置", JSONObject.toJSONString(DatumEncryptConfig.defaultConfig)),

    ;

    Object defaultValue;
    String name;


    MeetingParamConfig(String name, Object defaultValue) {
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
     * 计时器配置
     * @author chenjc
     * @date 2024/3/26 15:58
     */
    @Data
    @FieldNameConstants
    @Accessors(chain = true)
    public static class ShowTimerConfig {

        //off|on
        private String switches;
        //desc|asc
        private String type;
        private Integer allTime;
        private Integer redTime;

        //默认配置
        public static ShowTimerConfig defaultConfig = new ShowTimerConfig().setSwitches("off").setType("asc").setAllTime(60).setRedTime(600);
    }

    /**
     * 文件加密配置
     * @author chenjc
     * @date 2025-03-03 16:46
     */
    @Data
    @FieldNameConstants
    @Accessors(chain = true)
    public static class DatumEncryptConfig implements Serializable {

        private static final long serialVersionUID = 4402530312008633194L;

        private boolean enable;
        //解密方案1：使用时解密，2：下载时解密
        private int decryptScheme;
        //小于等于该长度的文件全部加密
        private long allEncryptSize;
        private int bodySize;
        private int headSize;
        //默认配置
        public static DatumEncryptConfig defaultConfig = new DatumEncryptConfig().setEnable(false).setDecryptScheme(2).setAllEncryptSize(2097152).setBodySize(10240).setHeadSize(64);
    }


}