package com.deskmedia.business.device.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

/**
 * <p>
 * 命令名
 * </p>
 *
 * @author Jun
 * @since 2019-09-05
 */
@Data
@FieldNameConstants
@EqualsAndHashCode(of = "pkid")
@Accessors(chain = true)
@TableName("tbl_command_name")
public class CommandName extends BaseEntity {

    private static final long serialVersionUID = 1L;


    /**
     * 命令id
     */
    @TableField("command_id")
    private String commandId;


    /**
     * 命令名
     */
    @TableField("name")
    private String name;

}
