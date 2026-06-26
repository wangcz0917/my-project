package com.deskmedia.business.device.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

/**
 * <p>
 * 
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-19
 */
@TableName("tbl_command_type_rel")
@EqualsAndHashCode(of = "pkid", callSuper = true)
@Accessors(chain = true)
@Data
@FieldNameConstants
public class CommandTypeRel extends BaseEntity {

    private static final long serialVersionUID=1L;



    /**
     * 父id，值为command_type表主键
     */
    @JSONField(name = "pid")
    @TableField("parent_id")
    private String parentId;

    /**
     * 子id，值为command_type表主键
     */
    @JSONField(name = "cid")
    @TableField("child_id")
    private String childId;


    /**
     * 父设备命令id，值为device_command表主键
     */
    @JSONField(name = "pActionId")
    @TableField("parent_action_id")
    private String parentActionId;

    /**
     * 子设备命令id，值为device_command表主键
     */
    @JSONField(name = "cActionId")
    @TableField("child_action_id")
    private String childActionId;

    /**
     * 0为相反操作，1为正常(数据库配置默认为1)
     */
    @TableField("is_open")
    private Integer isOpen;



}
