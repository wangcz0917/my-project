package com.deskmedia.business.device.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.Date;

//设备监控详情表
@Data
@FieldNameConstants
@TableName("tbl_equipment_monitoring_history")
public class EquipmentMonitoringHistory extends BaseEntity {

    /**
     * 设备监控表id
     */
    @TableField("equmonitoring_id")
    @JSONField(name = "equmonitoringID")
    private String equmonitoringId;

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
     * wifi名称
     */
    @JSONField(name = "wifissid")
    @TableField("wifi_ssid")
    private String wifiSsid;

    /**
     * 可用内存大小
     */
    @TableField("avail_memory")
    @JSONField(name = "availMem")
    private String availMemory;

    /**
     *
     */
    @TableField("fill_time")
    private Date fillTime;

    /**
     * 更多信息
     */
    @TableField("more_information")
    private String moreInformation;

    /**
     *
     */
    @TableField("ext1")
    private String ext1;

    @TableField(exist = false)
    private String fillTimeStr;

    public EquipmentMonitoringHistory() {
    }

    public EquipmentMonitoringHistory(String equmonitoringId, Integer status, String network, String wifiSsid, Date fillTime, String availMemory) {
        this.equmonitoringId = equmonitoringId;
        this.status = status;
        this.network = network;
        this.fillTime = fillTime;
        this.wifiSsid = wifiSsid;
        this.availMemory = availMemory;
    }

}
