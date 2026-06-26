package com.deskmedia.business.device.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-12
 */
@Data
@FieldNameConstants
@TableName("tbl_device_protocol")
public class DeviceProtocol implements Serializable {

    private static final long serialVersionUID=1L;

    @TableId(type = IdType.ASSIGN_UUID)
    @JSONField(name = "id")
    protected String pkid;

    /**
     * 控制端类型，枚举值，1：中控，2：zigbee，3：网转串 等等···
     */
    @TableField("type")
    private Integer type;


    /**
     * 网络协议
     */
    @TableField("ip")
    private String ip;

    /**
     * 端口号
     */
    @TableField("port")
    private Integer port;

    /**
     * 波特率
     */
    @TableField("baud_rate")
    private Integer baudRate;

    /**
     * com口
     */
    @TableField("com_type")
    private String comType;

    /**
     * 描述
     */
    @TableField("description")
    private String description;

    /**
     * 串口号
     */
    @TableField("serial_port")
    private String serialPort;

    /**
     * 编码格式
     */
    @TableField("code")
    private Integer code;

    /**
     * mac地址
     */
    @TableField("mac_address")
    private String macAddress;

    /**
     * 命令发送次数 默认为1
     */
    @TableField("command_count")
    private Integer commandCount;


    /**
     * 命令延迟毫秒数
     */
    @TableField("millisecond")
    private Long millisecond;

}
