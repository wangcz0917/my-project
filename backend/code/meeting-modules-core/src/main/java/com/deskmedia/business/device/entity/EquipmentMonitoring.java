package com.deskmedia.business.device.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.node.entity.Node;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.Date;

//设备监控详情表
@Data
@FieldNameConstants
@TableName("tbl_equipment_monitoring")
public class EquipmentMonitoring extends BaseEntity {

    /**
     * 终端id
     */
    @TableField("node_id")
    @JSONField(name = "nodeID")
    private String nodeId;

    /**
     * 用户id
     */
    @TableField("user_id")
    @JSONField(name = "userID")
    private String userId;

    /**
     * 会议id
     */
    @TableField("meeting_id")
    @JSONField(name = "meetingID")
    private String meetingId;


    /**
     * 可立控场景
     */
    @TableField("situation_id")
    @JSONField(name = "situationID")
    private String situationId;

    /**
     * 终端地址
     */
    @TableField("node_mac")
    private String nodeMac;


    /**
     * 设备状态 0：离线；1在线
     */
    @TableField("status")
    private Integer status;


    /**
     * 网络状态
     */
    @TableField("network")
    private String network;

    /**
     * 电量
     */
    @TableField("wifi_ssid")
    @JSONField(name = "wifisid")
    private String wifiSsid;

    /**
     * 电量
     */
    @TableField("current_battery")
    private String currentBattery;


    /**
     * 序列号
     */
    @TableField("serial_id")
    private String serialId;

    /**
     * CPU信息
     */
    @TableField("cpu_info")
    private String cpuInfo;

    /**
     * 内存大小
     */
    @TableField("total_memory")
    @JSONField(name = "totalMem")
    private String totalMemory;

    /**
     * 内存剩余可用大小
     */
    @TableField("avail_memory")
    @JSONField(name = "availMem")
    private String availMemory;

    /**
     * 存储大小
     */
    @TableField("total_space")
    private String totalSpace;

    /**
     * 剩余存储空间
     */
    @TableField("available_space")
    private String availableSpace;

    /**
     * 设备分辨率
     */
    @TableField("display_metrics")
    private String displayMetrics;

    /**
     * 安卓系统
     */
    @TableField("release_version")
    private String releaseVersion;

    /**
     * 设备时间信息
     */
    @TableField("time_stamp_string")
    private String timeStampString;

    /**
     * 设备语言
     */
    @TableField("language")
    private String language;

    /**
     * 保存时间
     */
    @TableField("fill_time")
    private Date fillTime;

    /**
     * 最后操作时间
     */
    @TableField("last_operate_time")
    private Date lastOperateTime;

    /**
     * 更多信息 {"IP":"192.168.90.227","isCharging":true,"model":"MRR-W29","sdkVersion":"31","manufacturer":"HUAWEI"}
     */
    @TableField("more_information")
    private String moreInformation;

    /**
     * MDM
     */
    @TableField("ext1")
    private String ext1;

    /**
     * 拓展信息2
     */
    @TableField("ext2")
    private String ext2;

    /**
     * 拓展信息3
     */
    @TableField("ext3")
    private String ext3;

    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private String nickName;

    /***
     * 终端信息
     */
    @TableField(exist = false)
    private Node node;

    //可立控场景
    @TableField(exist = false)
    private String situationName;

    @TableField(exist = false)
    private String lastOperateTimeStr;

}
