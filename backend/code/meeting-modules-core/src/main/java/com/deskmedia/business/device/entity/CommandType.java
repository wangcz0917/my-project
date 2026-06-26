package com.deskmedia.business.device.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.dto.CommandTypeGroupDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.util.List;

/**
 * <p>
 * 命令类型
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-16
 */
@Data
@FieldNameConstants
@EqualsAndHashCode(of = "pkid")
@Accessors(chain = true)
@TableName("tbl_command_type")
public class CommandType extends BaseEntity {

    private static final long serialVersionUID=1L;


    /**
     * 描述
     */
    @TableField("description")
    private String description;


    /**
     * Mac地址
     */
    @TableField("mac")
    private String mac;


    /**
     * 行为类型
     */
    @TableField("action_type")
    private Integer actionType;

    /**
     * 动作为1，设备为2
     */
    @TableField("command_id")
    private String commandId;

    /**
     * 控制设备id
     */
    @TableField("control_device_id")
    private String controlDeviceId;


    /**
     * 会议室id
     */
    @TableField("boardroom_id")
    private String boardroomId;

    /**
     * 图片地址
     */
    @TableField("image_url")
    private String imageUrl;

    /**
     * 是否开启
     */
    @TableField("is_open")
    private Boolean isOpen;


    /**
     * 设备类型 1-单个设备 2-组合设备 3-矩阵设备
     */
    @TableField("device_type")
    private Integer deviceType;

    /**
     * 矩阵输入输出口号 负数为输出 整数输入
     */
    @TableField("matrix_port")
    private Integer matrixPort;

    /**
     * 展示
     */
    @TableField("is_show")
    private Integer isShow;

    /**
     * 端口
     */
    @TableField("port")
    private String port;



    /**
     * 所属会议室名称
     * */
    @TableField(exist = false)
    private String boardroomName;

    /**
     * 开启命令
     */
    @TableField(exist = false)
    private String deviceOn;

    /**
     * 关闭命令
     */
    @TableField(exist = false)
    private String deviceOff;


    @TableField(exist = false)
    private DeviceProtocol deviceProtocol;


    @TableField(exist = false)
    private List<DeviceCommand> deviceCommands;


    @TableField(exist = false)
    private List<CommandTypeRel> commandTypeRels;


    @TableField(exist = false)
    private List<CommandType> children;


    @TableField(exist = false)
    private List<String> deviceActionAlias;
    /**
     * 别名
     */
    @TableField(exist = false)
    private List<CommandName> names;


    @TableField(exist = false)
    private Boolean isLongConnection;


    @TableField(exist = false)
    private Boolean isHex;


    @TableField(exist = false)
    private String executeCommand;


    @TableField(exist = false)
    private Boolean isParent;


    @TableField(exist = false)
    private CommandTypeGroupDTO commandTypeGroupDTO;
}
