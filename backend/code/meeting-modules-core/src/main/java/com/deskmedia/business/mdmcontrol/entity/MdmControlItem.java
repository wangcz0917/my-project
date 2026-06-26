package com.deskmedia.business.mdmcontrol.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_mdm_control_item")
public class MdmControlItem extends BaseEntity {


    /**
     * 控制项名
     */
    @TableField("item_name")
    private String itemName;

    /**
     * 控制项编号
     * @see com.deskmedia.enumer.mdmcontrol.MdmControlItemEnum
     */
    @TableField("item_no")
    private String itemNo;

    /**
     * 控制项值
     */
    @TableField("item_value")
    private String itemValue;

    /**
     * 控制项值类型
     * @see com.deskmedia.enumer.mdmcontrol.MdmControlItemValueTypeEnum
     */
    @TableField("item_value_type")
    private Integer itemValueType;

    /**
     * 控制项描述
     */
    @TableField("description")
    private String description;

    /**
     * 排序号
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 是否禁用控制项
     */
    @TableField("is_disable")
    private Boolean isDisable;

}
