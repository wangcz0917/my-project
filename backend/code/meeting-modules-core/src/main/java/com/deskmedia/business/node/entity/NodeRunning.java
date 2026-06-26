package com.deskmedia.business.node.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tnoderunning")
public class NodeRunning extends BaseEntity {

    @TableField("GUID")
    private String guid;

    @TableField("MacId")
    private String macId;

    /**
     * 设备类型
     */
    @TableField("EqpType")
    private Integer eqpType;

    /**
     * 程序类型
     */
    @TableField("AppType")
    private Integer appType;

    /**
     * 设备厂商
     */
    @TableField("EquipmentBrand")
    private String brand;

    /**
     * 设备型号
     */
    @TableField("EquipmentModel")
    private String model;

    /**
     * 分辨率
     */
    @TableField("EquipmentResolution")
    private String resolution;

    /**
     * 缩放比
     */
    @TableField("EquipmentZoomRatio")
    private Double zoomRatio;

    /**
     * 内存大小
     */
    @TableField("EquipmentDisSize")
    private Double disSize;

    /**
     * 电量
     */
    @TableField("RunningElectricity")
    private Double electricity;

    /**
     * 运行状态
     */
    @TableField("RunningBusState")
    private Integer busState;

    /**
     * 剩余存储 GB
     */
    @TableField("RunningRemainingStorage")
    private Double remainingStorage;

    /**
     * 剩余内存 GB
     */
    @TableField("RunningRemainingMemory")
    private Double remainingMemory;

    /**
     * cpu使用情况
     */
    @TableField("RunningCpu")
    private Double cpu;

    /**
     * 网络延迟 MS
     */
    @TableField("RunningNetworkDelay")
    private Integer networkDelay;

    /**
     * 运行环境
     */
    @TableField("Environments")
    private String environments;

    /**
     * 客户端应用程序
     */
    @TableField("BusinessAppName")
    private String appName;

    /**
     * 版本号
     */
    @TableField("BusinessVersion")
    private String version;

    /**
     * 静态文件版本
     */
    @TableField("BusinessStaticVersion")
    private String staticVersion;

    /**
     * 站点地址
     */
    @TableField("BusinessWebUrl")
    private String webUrl;

    /**
     * mac地址
     */
    @TableField("NetworkMac")
    private String mac;

    /**
     * ip地址
     */
    @TableField("NetworkIp")
    private String ip;

    /**
     * 无线名称
     */
    @TableField("NetworkWirelessName")
    private String wirelessName;

    /**
     * 操作系统类型
     */
    @TableField("OsType")
    private String osType;

    /**
     * 版本号
     */
    @TableField("OsVersion")
    private String osVersion;


    /**
     * 终端心跳状态 0.停止 1.正常
     */
    @TableField("State")
    private Integer state;

    /**
     * 终端心跳状态 0.停止 1.正常
     */
    @TableField(exist = false)
    private String stateType;


    @TableField("IsDel")
    private Integer isDel;


}
