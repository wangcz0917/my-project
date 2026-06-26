package com.deskmedia.enumer.config;


import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.deskmedia.base.BaseEnum;
import com.deskmedia.enumer.NodeRiseFallCommand;
import com.deskmedia.enumer.NodeTypeEnum;
import com.deskmedia.enumer.RemoteSignalTypeEnum;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 会议室参数配置项
 * @author chenjc
 * @date 2024/1/17 19:52
 */
public enum BoardroomParamConfig implements BaseEnum<String, Object> {

    /**
     * 文件水印配置
     */
    FILE_WATERMARK("文件水印配置", "0"),

    /**
     * 桌牌线程数配置
     */
    TABLE_CARD_THREAD_NUMBER("桌牌线程数配置", "3"),

    /**
     * 中控控制开关
     */
    CENTER_CONTROL_SWITCH("中控控制开关", "0"),

    /**
     * 推流配置
     */
    PUSH_STREAM("推流配置", JSONObject.toJSONString(PushStreamConfig.defaultConfig)),

    /**
     * 远程信号
     */
    REMOTE_SIGNAL("远程信号", JSONObject.toJSONString(RemoteSignalConfig.defaultConfig)),

    /**
     * 云盘wifi配置
     */
    CLOUD_DISK_WIFI("云盘wifi配置", JSONObject.toJSONString(new CloudDiskWifiConfig(), SerializerFeature.WriteNullStringAsEmpty)),

    /**
     * 升降命令类型配置
     */
    LIFTING_COMMAND_TYPE("升降命令类型配置", NodeRiseFallCommand.STANDARD_RISE_FALL_COMMAND.getValue()),

    /**
     * 启用条形码配置
     */
    ENABLE_BAR_CODING("启用条形码配置", "0"),

    /**
     * 启用文件发送邮件
     */
    ENABLE_FILE_SEND_EMAIL("启用文件发送邮件", "0"),

    /**
     * WiFi白名单
     */
    WIFI_WHITE_LIST("WiFi白名单", null),

    /**
     * 电子围栏配置
     */
    ELECTRONIC_FENCE_LIST("电子围栏配置", null),


    /**
     * 电子围栏版本配置
     */
    ELECTRONIC_FENCE_VERSION("电子围栏版本配置", null),

    /**
     * 桌牌配置
     */
    TABLE_CONFIG("桌牌配置", JSONObject.toJSONString(TableConfig.defaultTableConfig)),

    /**
     * 升降终端子网掩码配置
     * 用于设备唤醒时计算广播地址
     */
    ELEVATOR_NODE_SUBNET_MASK("升降终端子网掩码配置", "255.255.255.0"),

    ;

    Object defaultValue;
    String name;



    BoardroomParamConfig(String name, Object defaultValue) {
        this.defaultValue = defaultValue;
        this.name = name;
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
    public static class TableConfig{
        //桌牌线程数
        private Integer threadNumber;
        //桌牌网段
        private String tableNetworkSegment;
        //桌牌默认端口
        private Integer tableDefaultPort;
        //终端自动绑定
        private String nodeAutomaticBind;
        //终端自动绑定的桌牌类型
        private Integer tableNodeType;
        //默认配置
        public static TableConfig defaultTableConfig = new TableConfig().setThreadNumber(3).setTableNetworkSegment("192.168.87.*").setTableDefaultPort(8088).setNodeAutomaticBind("0").setTableNodeType(NodeTypeEnum.tablePlate.getValue());

    }


    /**
     * 桌牌配置
     */
    @Data
    @Accessors(chain = true)
    public static class PushStreamConfig{
        private String rtmpUrl;
        private String webrtcUrl;

        //默认配置
        public static PushStreamConfig defaultConfig = new PushStreamConfig().setRtmpUrl("rtmp://192.168.88.3:1935/live/").setWebrtcUrl("webrtc://192.168.88.3:444/live/livestream");

    }

    /**
     * 桌牌配置
     */
    @Data
    @Accessors(chain = true)
    public static class RemoteSignalConfig{

        /**
         * @see com.deskmedia.enumer.RemoteSignalTypeEnum
         */
        private Integer type;
        private String url;

        //默认配置
        public static RemoteSignalConfig defaultConfig = new RemoteSignalConfig().setType(RemoteSignalTypeEnum.rtmp.getValue()).setUrl("rtmp://192.168.88.6:1935/live/live200");
    }

    /**
     * 桌牌配置
     */
    @Data
    @Accessors(chain = true)
    public static class CloudDiskWifiConfig{

        private String wifiName;
        private String password;

    }




}
