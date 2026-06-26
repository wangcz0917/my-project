package com.deskmedia.business.device.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

/**
 * <p>
 *
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-16
 */
@Data
@FieldNameConstants
@EqualsAndHashCode(of = "pkid")
@Accessors(chain = true)
@TableName("tbl_device_command")
public class DeviceCommand implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_UUID)
    @JSONField(name = "id")
    private String pkid;


    /**
     * 设备控制编号，值为command_type主键
     */
    @TableField("device_id")
    private String deviceId;

    /**
     * 开或者关或者其它命令，值为command_type主键
     */
    @TableField("action_id")
    private String actionId;

    /**
     * 命令内容
     */
    @TableField("command")
    private String command;

    /**
     * 最终执行的命令内容
     */
    @TableField("is_long_connection")
    private Boolean isLongConnection;

    /**
     * 额外命令
     */
    @TableField("execute_command")
    private String executeCommand;

    /**
     * 编码
     */
    @TableField("is_hex")
    private Boolean isHex;

    @TableField(exist = false)
    private String actionName;

}
